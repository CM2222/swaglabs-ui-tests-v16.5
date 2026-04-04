package com.swaglabs.automation.reporting;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.config.FrameworkConstants;
import com.swaglabs.automation.config.RemoteConfig;
import com.swaglabs.automation.config.RemoteMetadataResolver;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Writes launch-wide environment metadata so Allure reports are easier to interpret.
 */
public final class AllureEnvironmentWriter {

    private static final AtomicBoolean WRITTEN = new AtomicBoolean(false);

    private AllureEnvironmentWriter() {
        // Utility class
    }

    public static void write() {
        if (!WRITTEN.compareAndSet(false, true)) {
            return;
        }

        try {
            ExecutionConfig executionConfig = ExecutionConfig.current();
            Path resultsDirectory = Paths.get(FrameworkConstants.ALLURE_RESULTS_FOLDER);
            Files.createDirectories(resultsDirectory);
            Path environmentFile = resultsDirectory.resolve("environment.properties");

            Properties properties = new Properties();
            properties.setProperty("env", executionConfig.getEnvironmentName());
            properties.setProperty("browser", executionConfig.getBrowserType().name().toLowerCase());
            properties.setProperty("headless", String.valueOf(executionConfig.isHeadless()));
            properties.setProperty("execution.mode", executionConfig.getExecutionMode().name().toLowerCase());
            properties.setProperty("baseUrl", executionConfig.getBaseUrl());
            properties.setProperty("os.name", System.getProperty("os.name", "unknown"));
            properties.setProperty("java.version", System.getProperty("java.version", "unknown"));

            addLaunchMetadata(properties, executionConfig);

            try (OutputStream outputStream = Files.newOutputStream(environmentFile)) {
                properties.store(outputStream, "Allure environment metadata");
            }
        } catch (IOException exception) {
            throw new RuntimeException("Unable to write Allure environment metadata.", exception);
        }
    }

    private static void addLaunchMetadata(Properties properties, ExecutionConfig executionConfig) {
        RemoteConfig remoteConfig = executionConfig.getRemoteConfig();
        putIfPresent(properties, "remote.provider", optionalOf(remoteConfig.getProvider()));
        putIfPresent(properties, "remote.build.name", RemoteMetadataResolver.resolveRemoteBuildName());
        putIfPresent(properties, "remote.session.name", RemoteMetadataResolver.resolveRemoteSessionName());
        putIfPresent(properties, "browser.version", remoteConfig.getBrowserVersion());
        putIfPresent(properties, "platform.name", remoteConfig.getPlatformName());

        if (executionConfig.getExecutionMode().name().equalsIgnoreCase("grid")) {
            properties.setProperty("grid.url", remoteConfig.getGridUrl());
        }

        Map<String, String> ciMetadata = new LinkedHashMap<String, String>();
        ciMetadata.put("ci", firstNonBlank(System.getProperty("ci"), System.getenv("CI")));
        ciMetadata.put("ci.job.name", firstNonBlank(System.getProperty("job.name"), System.getenv("JOB_NAME"), System.getenv("GITHUB_WORKFLOW")));
        ciMetadata.put("ci.build.number", firstNonBlank(System.getProperty("build.number"), System.getenv("BUILD_NUMBER"), System.getenv("GITHUB_RUN_NUMBER")));
        ciMetadata.put("ci.build.url", firstNonBlank(System.getProperty("build.url"), System.getenv("BUILD_URL"), System.getenv("GITHUB_SERVER_URL")));
        ciMetadata.put("ci.run.id", firstNonBlank(System.getProperty("run.id"), System.getenv("GITHUB_RUN_ID")));
        ciMetadata.put("git.branch", firstNonBlank(System.getProperty("git.branch"), System.getenv("BRANCH_NAME"), System.getenv("GIT_BRANCH"), System.getenv("GITHUB_REF_NAME")));
        ciMetadata.put("git.commit", firstNonBlank(System.getProperty("git.commit"), System.getenv("GIT_COMMIT"), System.getenv("GITHUB_SHA")));

        for (Map.Entry<String, String> entry : ciMetadata.entrySet()) {
            if (isNotBlank(entry.getValue())) {
                properties.setProperty(entry.getKey(), entry.getValue().trim());
            }
        }
    }

    private static void putIfPresent(Properties properties, String key, Optional<String> value) {
        if (value.isPresent()) {
            properties.setProperty(key, value.get());
        }
    }

    private static Optional<String> optionalOf(String value) {
        if (value == null || value.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(value.trim());
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (isNotBlank(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

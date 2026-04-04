package com.swaglabs.automation.hooks;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.config.RemoteMetadataResolver;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public final class CloudSessionAnnotator {

    private static final Logger LOGGER = LogManager.getLogger(CloudSessionAnnotator.class);

    private CloudSessionAnnotator() {
    }

    public static void annotateSessionName(Scenario scenario, WebDriver driver, ExecutionConfig executionConfig) {
        String remoteProvider = executionConfig.getRemoteConfig().getProvider();
        if (!executionConfig.isCloudExecution() || remoteProvider.isEmpty() || !(driver instanceof JavascriptExecutor)) {
            return;
        }

        String sessionName = buildSessionName(scenario);
        try {
            JavascriptExecutor javascriptExecutor = (JavascriptExecutor) driver;
            if ("browserstack".equals(remoteProvider)) {
                javascriptExecutor.executeScript(buildBrowserStackExecutorScript("setSessionName", "name", sessionName));
            } else if ("saucelabs".equals(remoteProvider)) {
                javascriptExecutor.executeScript("sauce:job-name=" + sessionName);
            }
        } catch (Exception exception) {
            LOGGER.warn("Unable to annotate cloud session name for provider '{}' and scenario '{}'.",
                    remoteProvider,
                    scenario.getName(),
                    exception);
        }
    }

    public static void annotateSessionResult(Scenario scenario, WebDriver driver, ExecutionConfig executionConfig) {
        String remoteProvider = executionConfig.getRemoteConfig().getProvider();
        if (!executionConfig.isCloudExecution() || remoteProvider.isEmpty() || !(driver instanceof JavascriptExecutor)) {
            return;
        }

        String status = scenario.isFailed() ? "failed" : "passed";
        try {
            JavascriptExecutor javascriptExecutor = (JavascriptExecutor) driver;
            if ("browserstack".equals(remoteProvider)) {
                String reason = scenario.isFailed()
                        ? "Scenario failed: " + scenario.getName()
                        : "Scenario passed: " + scenario.getName();
                javascriptExecutor.executeScript(buildBrowserStackExecutorScript(
                        "setSessionStatus",
                        "status",
                        status,
                        "reason",
                        reason));
            } else if ("saucelabs".equals(remoteProvider)) {
                javascriptExecutor.executeScript("sauce:job-result=" + status);
            }
        } catch (Exception exception) {
            LOGGER.warn("Unable to annotate cloud session result for provider '{}' and scenario '{}'.",
                    remoteProvider,
                    scenario.getName(),
                    exception);
        }
    }

    private static String buildSessionName(Scenario scenario) {
        String configuredSessionName = RemoteMetadataResolver.resolveRemoteSessionName().orElse("").trim();
        if (configuredSessionName.isEmpty()) {
            return scenario.getName();
        }
        return configuredSessionName + " | " + scenario.getName();
    }

    private static String buildBrowserStackExecutorScript(String action, String firstArgumentKey, String firstArgumentValue) {
        return buildBrowserStackExecutorScript(action, firstArgumentKey, firstArgumentValue, null, null);
    }

    private static String buildBrowserStackExecutorScript(String action,
                                                          String firstArgumentKey,
                                                          String firstArgumentValue,
                                                          String secondArgumentKey,
                                                          String secondArgumentValue) {
        StringBuilder scriptBuilder = new StringBuilder();
        scriptBuilder.append("browserstack_executor: {\"action\": \"")
                .append(escapeForJson(action))
                .append("\", \"arguments\": {\"")
                .append(escapeForJson(firstArgumentKey))
                .append("\": \"")
                .append(escapeForJson(firstArgumentValue))
                .append("\"");

        if (secondArgumentKey != null && secondArgumentValue != null) {
            scriptBuilder.append(", \"")
                    .append(escapeForJson(secondArgumentKey))
                    .append("\": \"")
                    .append(escapeForJson(secondArgumentValue))
                    .append("\"");
        }

        scriptBuilder.append("}}");
        return scriptBuilder.toString();
    }

    private static String escapeForJson(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}

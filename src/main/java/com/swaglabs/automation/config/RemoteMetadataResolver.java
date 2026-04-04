package com.swaglabs.automation.config;

import java.util.Optional;

/**
 * Resolves remote-execution metadata from explicit framework config first,
 * then from common CI environment variables when the config values are blank.
 */
public final class RemoteMetadataResolver {

    private RemoteMetadataResolver() {
        // Utility class
    }

    public static Optional<String> resolveRemoteBuildName() {
        Optional<String> configuredValue = ConfigManager.getOptional("remote.build.name");
        if (configuredValue.isPresent()) {
            return configuredValue;
        }

        String pipelineName = firstNonBlankEnv(
                "BUILD_TAG",
                "GITHUB_WORKFLOW",
                "CI_PIPELINE_NAME",
                "BUILD_DEFINITIONNAME",
                "TEAMCITY_PROJECT_NAME",
                "BUILDKITE_PIPELINE_SLUG",
                "CIRCLE_PROJECT_REPONAME"
        );
        String buildNumber = firstNonBlankEnv(
                "BUILD_NUMBER",
                "GITHUB_RUN_NUMBER",
                "CI_PIPELINE_ID",
                "BUILD_BUILDNUMBER",
                "TEAMCITY_BUILD_ID",
                "BUILDKITE_BUILD_NUMBER",
                "CIRCLE_BUILD_NUM"
        );

        if (isNotBlank(pipelineName) && isNotBlank(buildNumber)) {
            return Optional.of(pipelineName.trim() + " #" + buildNumber.trim());
        }

        String fallbackValue = firstNonBlankEnv(
                "BUILD_TAG",
                "GITHUB_WORKFLOW",
                "CI_PIPELINE_NAME",
                "BUILD_BUILDNUMBER",
                "TEAMCITY_BUILD_ID",
                "BUILDKITE_BUILD_NUMBER",
                "CIRCLE_BUILD_NUM"
        );
        if (isNotBlank(fallbackValue)) {
            return Optional.of(fallbackValue.trim());
        }

        return Optional.empty();
    }

    public static Optional<String> resolveRemoteSessionName() {
        Optional<String> configuredValue = ConfigManager.getOptional("remote.session.name");
        if (configuredValue.isPresent()) {
            return configuredValue;
        }

        String fallbackValue = firstNonBlankEnv(
                "GITHUB_JOB",
                "JOB_NAME",
                "CI_JOB_NAME",
                "SYSTEM_JOBDISPLAYNAME",
                "TEAMCITY_BUILDCONF_NAME",
                "BUILDKITE_LABEL",
                "CIRCLE_JOB",
                "BUILD_TAG",
                "GITHUB_WORKFLOW"
        );
        if (isNotBlank(fallbackValue)) {
            return Optional.of(fallbackValue.trim());
        }

        return resolveRemoteBuildName();
    }

    private static String firstNonBlankEnv(String... environmentVariables) {
        for (String environmentVariable : environmentVariables) {
            String value = System.getenv(environmentVariable);
            if (isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

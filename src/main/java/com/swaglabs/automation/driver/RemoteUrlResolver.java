package com.swaglabs.automation.driver;

import com.swaglabs.automation.config.RemoteConfig;
import com.swaglabs.automation.exceptions.FrameworkException;

public final class RemoteUrlResolver {

    private RemoteUrlResolver() {
        // Utility class
    }

    public static String resolveCloudUrl(RemoteConfig remoteConfig) {
        String explicitRemoteUrl = remoteConfig.getExplicitRemoteUrl();
        if (!explicitRemoteUrl.isBlank()) {
            return explicitRemoteUrl;
        }

        if (remoteConfig.isBrowserStack()) {
            return buildBrowserStackUrl(remoteConfig);
        }
        if (remoteConfig.isSauceLabs()) {
            return buildSauceLabsUrl(remoteConfig);
        }

        throw new FrameworkException(
                "For execution.mode=cloud set either -Dremote.url=<url> or -Dremote.provider=browserstack|saucelabs with credentials in environment variables.");
    }

    private static String buildBrowserStackUrl(RemoteConfig remoteConfig) {
        String username = firstNonBlank(remoteConfig.getBrowserStackUsername().orElse(null), System.getenv("BROWSERSTACK_USERNAME"));
        String accessKey = firstNonBlank(remoteConfig.getBrowserStackAccessKey().orElse(null), System.getenv("BROWSERSTACK_ACCESS_KEY"));

        if (isBlank(username) || isBlank(accessKey)) {
            throw new FrameworkException(
                    "Missing BrowserStack credentials. Set BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY.");
        }
        return "https://" + username + ":" + accessKey + "@hub.browserstack.com/wd/hub";
    }

    private static String buildSauceLabsUrl(RemoteConfig remoteConfig) {
        String username = firstNonBlank(remoteConfig.getSauceUsername().orElse(null), System.getenv("SAUCE_USERNAME"));
        String accessKey = firstNonBlank(remoteConfig.getSauceAccessKey().orElse(null), System.getenv("SAUCE_ACCESS_KEY"));

        if (isBlank(username) || isBlank(accessKey)) {
            throw new FrameworkException("Missing Sauce Labs credentials. Set SAUCE_USERNAME and SAUCE_ACCESS_KEY.");
        }
        return remoteConfig.getSauceRegionUrl().replace("https://", "https://" + username + ":" + accessKey + "@");
    }

    private static String firstNonBlank(String firstValue, String secondValue) {
        if (!isBlank(firstValue)) {
            return firstValue;
        }
        return secondValue;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

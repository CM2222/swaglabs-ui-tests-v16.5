package com.swaglabs.automation.config;

import java.util.Optional;

public final class RemoteConfig {

    private final String gridUrl;
    private final String explicitRemoteUrl;
    private final String provider;
    private final String browserVersion;
    private final String platformName;
    private final boolean acceptInsecureCerts;
    private final String browserBinaryPath;
    private final String chromiumRemoteAllowOrigins;
    private final boolean chromiumExcludeEnableAutomationSwitch;
    private final String remoteOs;
    private final String remoteOsVersion;
    private final String remoteProjectName;
    private final boolean browserStackLocal;
    private final boolean remoteWebSocketEnabled;
    private final String sauceRegionUrl;
    private final String browserStackUsername;
    private final String browserStackAccessKey;
    private final String sauceUsername;
    private final String sauceAccessKey;

    public RemoteConfig(String gridUrl,
                        String explicitRemoteUrl,
                        String provider,
                        String browserVersion,
                        String platformName,
                        boolean acceptInsecureCerts,
                        String browserBinaryPath,
                        String chromiumRemoteAllowOrigins,
                        boolean chromiumExcludeEnableAutomationSwitch,
                        String remoteOs,
                        String remoteOsVersion,
                        String remoteProjectName,
                        boolean browserStackLocal,
                        boolean remoteWebSocketEnabled,
                        String sauceRegionUrl,
                        String browserStackUsername,
                        String browserStackAccessKey,
                        String sauceUsername,
                        String sauceAccessKey) {
        this.gridUrl = safeTrim(gridUrl);
        this.explicitRemoteUrl = safeTrim(explicitRemoteUrl);
        this.provider = normaliseProvider(provider);
        this.browserVersion = safeTrim(browserVersion);
        this.platformName = safeTrim(platformName);
        this.acceptInsecureCerts = acceptInsecureCerts;
        this.browserBinaryPath = safeTrim(browserBinaryPath);
        this.chromiumRemoteAllowOrigins = safeTrim(chromiumRemoteAllowOrigins);
        this.chromiumExcludeEnableAutomationSwitch = chromiumExcludeEnableAutomationSwitch;
        this.remoteOs = safeTrim(remoteOs);
        this.remoteOsVersion = safeTrim(remoteOsVersion);
        this.remoteProjectName = safeTrim(remoteProjectName);
        this.browserStackLocal = browserStackLocal;
        this.remoteWebSocketEnabled = remoteWebSocketEnabled;
        this.sauceRegionUrl = safeTrim(sauceRegionUrl);
        this.browserStackUsername = safeTrim(browserStackUsername);
        this.browserStackAccessKey = safeTrim(browserStackAccessKey);
        this.sauceUsername = safeTrim(sauceUsername);
        this.sauceAccessKey = safeTrim(sauceAccessKey);
    }

    public String getGridUrl() {
        return gridUrl;
    }

    public String getExplicitRemoteUrl() {
        return explicitRemoteUrl;
    }

    public String getProvider() {
        return provider;
    }

    public Optional<String> getBrowserVersion() {
        return optionalOf(browserVersion);
    }

    public Optional<String> getPlatformName() {
        return optionalOf(platformName);
    }

    public boolean isAcceptInsecureCerts() {
        return acceptInsecureCerts;
    }

    public Optional<String> getBrowserBinaryPath() {
        return optionalOf(browserBinaryPath);
    }

    public Optional<String> getChromiumRemoteAllowOrigins() {
        return optionalOf(chromiumRemoteAllowOrigins);
    }

    public boolean isChromiumExcludeEnableAutomationSwitch() {
        return chromiumExcludeEnableAutomationSwitch;
    }

    public Optional<String> getRemoteOs() {
        return optionalOf(remoteOs);
    }

    public Optional<String> getRemoteOsVersion() {
        return optionalOf(remoteOsVersion);
    }

    public Optional<String> getRemoteProjectName() {
        return optionalOf(remoteProjectName);
    }

    public boolean isBrowserStackLocal() {
        return browserStackLocal;
    }

    public boolean isRemoteWebSocketEnabled() {
        return remoteWebSocketEnabled;
    }

    public String getSauceRegionUrl() {
        return sauceRegionUrl;
    }

    public Optional<String> getBrowserStackUsername() {
        return optionalOf(browserStackUsername);
    }

    public Optional<String> getBrowserStackAccessKey() {
        return optionalOf(browserStackAccessKey);
    }

    public Optional<String> getSauceUsername() {
        return optionalOf(sauceUsername);
    }

    public Optional<String> getSauceAccessKey() {
        return optionalOf(sauceAccessKey);
    }

    public boolean isBrowserStack() {
        return "browserstack".equals(provider);
    }

    public boolean isSauceLabs() {
        return "saucelabs".equals(provider);
    }

    private static String safeTrim(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    private static String normaliseProvider(String value) {
        return safeTrim(value).toLowerCase();
    }

    private static Optional<String> optionalOf(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(value);
    }
}

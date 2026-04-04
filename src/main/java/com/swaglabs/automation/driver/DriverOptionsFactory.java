package com.swaglabs.automation.driver;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.config.RemoteConfig;
import com.swaglabs.automation.config.RemoteMetadataResolver;
import com.swaglabs.automation.driver.cloud.BrowserStackCapabilitiesBuilder;
import com.swaglabs.automation.driver.cloud.SauceLabsCapabilitiesBuilder;
import com.swaglabs.automation.enums.BrowserType;
import com.swaglabs.automation.enums.ExecutionMode;
import com.swaglabs.automation.exceptions.FrameworkException;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.safari.SafariOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;

public final class DriverOptionsFactory {

    private DriverOptionsFactory() {
    }

    public static MutableCapabilities getOptions(ExecutionConfig executionConfig) {
        BrowserType browserType = executionConfig.getBrowserType();
        boolean headless = executionConfig.isHeadless();
        MutableCapabilities options;

        switch (browserType) {
            case CHROME:
                options = getChromeOptions(executionConfig, headless);
                break;
            case FIREFOX:
                options = getFirefoxOptions(executionConfig, headless);
                break;
            case EDGE:
                options = getEdgeOptions(executionConfig, headless);
                break;
            case SAFARI:
                options = getSafariOptions(headless);
                break;
            default:
                throw new FrameworkException("Unsupported browser type: " + browserType);
        }

        applyGenericRemoteCapabilities(options, executionConfig);
        return options;
    }

    private static ChromeOptions getChromeOptions(ExecutionConfig executionConfig, boolean headless) {
        ChromeOptions options = new ChromeOptions();
        applyCommonChromiumOptions(options, executionConfig, headless);
        return options;
    }

    private static FirefoxOptions getFirefoxOptions(ExecutionConfig executionConfig, boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        applyBinaryPathIfPresent(options, executionConfig.getRemoteConfig());
        options.addPreference("dom.webnotifications.enabled", false);
        if (headless) {
            options.addArguments("-headless");
            options.addArguments("--width=" + executionConfig.getBrowserWindowWidth());
            options.addArguments("--height=" + executionConfig.getBrowserWindowHeight());
        }
        return options;
    }

    private static EdgeOptions getEdgeOptions(ExecutionConfig executionConfig, boolean headless) {
        EdgeOptions options = new EdgeOptions();
        applyCommonChromiumOptions(options, executionConfig, headless);
        return options;
    }

    private static SafariOptions getSafariOptions(boolean headless) {
        if (headless) {
            throw new FrameworkException("Safari does not support the headless flag in this framework. Run Safari headed.");
        }
        return new SafariOptions();
    }

    private static void applyCommonChromiumOptions(ChromiumOptions<?> options,
                                                    ExecutionConfig executionConfig,
                                                    boolean headless) {
        RemoteConfig remoteConfig = executionConfig.getRemoteConfig();
        applyBinaryPathIfPresent(options, remoteConfig);
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--guest");
        options.addArguments("--disable-features=PasswordManagerOnboarding,PasswordCheck");
        applyChromiumCompatibilityOverrides(options, remoteConfig);
        applyBrowserConsoleLogging(options, executionConfig);
        options.setExperimentalOption("prefs", buildChromiumPreferences());

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size="
                    + executionConfig.getBrowserWindowWidth()
                    + ","
                    + executionConfig.getBrowserWindowHeight());
        }
    }

    private static Map<String, Object> buildChromiumPreferences() {
        Map<String, Object> prefs = new HashMap<String, Object>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("autofill.profile_enabled", false);
        prefs.put("autofill.credit_card_enabled", false);
        return prefs;
    }

    private static void applyChromiumCompatibilityOverrides(ChromiumOptions<?> options, RemoteConfig remoteConfig) {
        Optional<String> remoteAllowOrigins = remoteConfig.getChromiumRemoteAllowOrigins();
        if (remoteAllowOrigins.isPresent()) {
            options.addArguments("--remote-allow-origins=" + remoteAllowOrigins.get());
        }

        if (remoteConfig.isChromiumExcludeEnableAutomationSwitch()) {
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        }
    }

    private static void applyBrowserConsoleLogging(ChromiumOptions<?> options, ExecutionConfig executionConfig) {
        if (!executionConfig.isCaptureBrowserConsoleLogsOnFailure()) {
            return;
        }

        LoggingPreferences loggingPreferences = new LoggingPreferences();
        loggingPreferences.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", loggingPreferences);
    }

    private static void applyBinaryPathIfPresent(ChromiumOptions<?> options, RemoteConfig remoteConfig) {
        Optional<String> binaryPath = remoteConfig.getBrowserBinaryPath();
        if (binaryPath.isPresent()) {
            options.setBinary(binaryPath.get());
        }
    }

    private static void applyBinaryPathIfPresent(FirefoxOptions options, RemoteConfig remoteConfig) {
        Optional<String> binaryPath = remoteConfig.getBrowserBinaryPath();
        if (binaryPath.isPresent()) {
            options.setBinary(binaryPath.get());
        }
    }

    private static void applyGenericRemoteCapabilities(MutableCapabilities options, ExecutionConfig executionConfig) {
        RemoteConfig remoteConfig = executionConfig.getRemoteConfig();
        setCapabilityIfPresent(options, "browserVersion", remoteConfig.getBrowserVersion());
        setCapabilityIfPresent(options, "platformName", remoteConfig.getPlatformName());
        options.setCapability("acceptInsecureCerts", remoteConfig.isAcceptInsecureCerts());

        Optional<String> remoteBuildName = RemoteMetadataResolver.resolveRemoteBuildName();
        Optional<String> remoteSessionName = RemoteMetadataResolver.resolveRemoteSessionName();

        if (executionConfig.getExecutionMode() != ExecutionMode.LOCAL && remoteSessionName.isPresent()) {
            options.setCapability("se:name", remoteSessionName.get());
        }

        if (remoteConfig.isBrowserStack()) {
            BrowserStackCapabilitiesBuilder.apply(options, remoteConfig, remoteBuildName, remoteSessionName);
        }

        if (remoteConfig.isSauceLabs()) {
            SauceLabsCapabilitiesBuilder.apply(options, remoteConfig, remoteBuildName, remoteSessionName);
        }
    }

    private static void setCapabilityIfPresent(MutableCapabilities options, String capabilityName, Optional<String> value) {
        if (value.isPresent()) {
            options.setCapability(capabilityName, value.get());
        }
    }
}

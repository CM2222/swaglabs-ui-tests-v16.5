package com.swaglabs.automation.driver;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.enums.BrowserType;
import com.swaglabs.automation.enums.ExecutionMode;
import com.swaglabs.automation.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.support.ThreadGuard;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Builds WebDriver instances based on configuration.
 */
public final class DriverFactory {

    private static final Logger LOGGER = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
        // Utility class
    }

    public static WebDriver createDriver() {
        ExecutionConfig executionConfig = ExecutionConfig.current();
        BrowserType browserType = executionConfig.getBrowserType();
        ExecutionMode executionMode = executionConfig.getExecutionMode();

        LOGGER.info("Creating driver | executionMode={} | browser={} | headless={}",
                executionMode,
                browserType,
                executionConfig.isHeadless());

        WebDriver driver = null;
        try {
            switch (executionMode) {
                case LOCAL:
                    driver = createLocalDriver(executionConfig);
                    break;
                case GRID:
                    driver = createGridDriver(executionConfig);
                    break;
                case CLOUD:
                    driver = createCloudDriver(executionConfig);
                    break;
                default:
                    throw new FrameworkException("Unsupported execution mode: " + executionMode);
            }

            applyDefaultBrowserConfiguration(driver, executionConfig);
            DriverManager.setDriver(driver);
            return driver;

        } catch (Exception exception) {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception cleanupException) {
                    LOGGER.warn("Unable to clean up partially created driver session.", cleanupException);
                }
            }

            if (exception instanceof FrameworkException) {
                throw (FrameworkException) exception;
            }
            throw new FrameworkException("Unable to create WebDriver session.", exception);
        }
    }

    private static WebDriver createLocalDriver(ExecutionConfig executionConfig) {
        BrowserType browserType = executionConfig.getBrowserType();
        switch (browserType) {
            case CHROME:
                return protect(new ChromeDriver((org.openqa.selenium.chrome.ChromeOptions) DriverOptionsFactory
                        .getOptions(executionConfig)));
            case FIREFOX:
                return protect(new FirefoxDriver((org.openqa.selenium.firefox.FirefoxOptions) DriverOptionsFactory
                        .getOptions(executionConfig)));
            case EDGE:
                return protect(new EdgeDriver(
                        (org.openqa.selenium.edge.EdgeOptions) DriverOptionsFactory.getOptions(executionConfig)));
            case SAFARI:
                return protect(new SafariDriver((org.openqa.selenium.safari.SafariOptions) DriverOptionsFactory
                        .getOptions(executionConfig)));
            default:
                throw new FrameworkException("Unsupported local browser type: " + browserType);
        }
    }

    private static WebDriver createGridDriver(ExecutionConfig executionConfig) {
        if (executionConfig.getBrowserType() == BrowserType.SAFARI) {
            throw new FrameworkException(
                    "Safari is not enabled for generic Grid execution in this framework. Use local Safari or a vendor cloud that supports Safari.");
        }
        return createRemoteDriver(executionConfig, executionConfig.getRemoteConfig().getGridUrl());
    }

    private static WebDriver createCloudDriver(ExecutionConfig executionConfig) {
        String remoteUrl = RemoteUrlResolver.resolveCloudUrl(executionConfig.getRemoteConfig());
        return createRemoteDriver(executionConfig, remoteUrl);
    }

    private static WebDriver createRemoteDriver(ExecutionConfig executionConfig, String remoteUrl) {
        MutableCapabilities options = DriverOptionsFactory.getOptions(executionConfig);

        try {
            return protect(new RemoteWebDriver(new URL(remoteUrl), options));
        } catch (MalformedURLException exception) {
            throw new FrameworkException("Remote URL is invalid: " + remoteUrl, exception);
        }
    }

    private static WebDriver protect(WebDriver driver) {
        return ThreadGuard.protect(driver);
    }

    private static void applyDefaultBrowserConfiguration(WebDriver driver, ExecutionConfig executionConfig) {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(executionConfig.getPageLoadTimeoutSeconds()));

        if (executionConfig.getExecutionMode() == ExecutionMode.LOCAL) {
            maximizeWithFallback(driver, executionConfig);
            return;
        }

        setDeterministicWindowSize(driver, executionConfig);
    }

    private static void maximizeWithFallback(WebDriver driver, ExecutionConfig executionConfig) {
        try {
            driver.manage().window().maximize();
        } catch (Exception exception) {
            setDeterministicWindowSize(driver, executionConfig);
        }
    }

    private static void setDeterministicWindowSize(WebDriver driver, ExecutionConfig executionConfig) {
        int width = executionConfig.getBrowserWindowWidth();
        int height = executionConfig.getBrowserWindowHeight();

        try {
            driver.manage().window().setSize(new Dimension(width, height));
        } catch (Exception exception) {
            LOGGER.warn("Unable to set deterministic browser window size to {}x{}.", width, height, exception);
            try {
                driver.manage().window().maximize();
            } catch (Exception maximizeException) {
                LOGGER.warn("Unable to maximize browser window after size fallback failure.", maximizeException);
            }
        }
    }
}

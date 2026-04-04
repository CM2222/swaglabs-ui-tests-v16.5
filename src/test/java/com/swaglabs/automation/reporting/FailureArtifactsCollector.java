package com.swaglabs.automation.reporting;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.utils.ScreenshotUtils;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import java.nio.charset.StandardCharsets;

public final class FailureArtifactsCollector {

    private static final Logger LOGGER = LogManager.getLogger(FailureArtifactsCollector.class);

    private FailureArtifactsCollector() {
    }

    public static void attachFailureArtifacts(Scenario scenario, WebDriver driver, ExecutionConfig executionConfig) {
        attachBrowserDiagnostics(scenario, driver, executionConfig);
        attachViewportScreenshot(scenario, driver);
        attachCurrentUrl(scenario, driver);
        attachPageSource(scenario, driver);
        saveViewportScreenshot(driver, scenario.getName());

        String strategy = executionConfig.getFailureScreenshotStrategy();
        if ("fullpage".equals(strategy) || "both".equals(strategy)) {
            attachFullPageScreenshot(scenario, driver);
            saveFullPageScreenshot(driver, scenario.getName());
        }
    }

    private static void attachBrowserDiagnostics(Scenario scenario, WebDriver driver, ExecutionConfig executionConfig) {
        try {
            BrowserDiagnosticsCollector.BrowserDiagnostics diagnostics = BrowserDiagnosticsCollector.collect(driver, executionConfig);
            if (diagnostics.getBrowserConsoleLog().isPresent()) {
                scenario.attach(diagnostics.getBrowserConsoleLog().get().getBytes(StandardCharsets.UTF_8),
                        "text/plain",
                        "failure-browser-console");
            }
            if (diagnostics.getLikelyJavascriptErrors().isPresent()) {
                scenario.attach(diagnostics.getLikelyJavascriptErrors().get().getBytes(StandardCharsets.UTF_8),
                        "text/plain",
                        "failure-likely-javascript-errors");
            }
        } catch (Exception exception) {
            LOGGER.error("Unable to attach browser diagnostics for scenario: {}", scenario.getName(), exception);
        }
    }

    private static void attachViewportScreenshot(Scenario scenario, WebDriver driver) {
        try {
            byte[] viewportScreenshot = ScreenshotUtils.captureViewportAsBytes(driver);
            scenario.attach(viewportScreenshot, "image/png", "failure-viewport");
        } catch (Exception exception) {
            LOGGER.error("Unable to attach viewport screenshot for scenario: {}", scenario.getName(), exception);
        }
    }

    private static void attachCurrentUrl(Scenario scenario, WebDriver driver) {
        try {
            scenario.attach(driver.getCurrentUrl().getBytes(StandardCharsets.UTF_8), "text/plain", "failure-url");
        } catch (Exception exception) {
            LOGGER.error("Unable to attach current URL for scenario: {}", scenario.getName(), exception);
        }
    }

    private static void attachPageSource(Scenario scenario, WebDriver driver) {
        try {
            scenario.attach(driver.getPageSource().getBytes(StandardCharsets.UTF_8), "text/html", "failure-page-source");
        } catch (Exception exception) {
            LOGGER.error("Unable to attach page source for scenario: {}", scenario.getName(), exception);
        }
    }

    private static void saveViewportScreenshot(WebDriver driver, String scenarioName) {
        try {
            String viewportPath = ScreenshotUtils.captureViewportToFile(driver, scenarioName + "_viewport");
            LOGGER.error("Scenario failed. Viewport screenshot saved to: {}", viewportPath);
        } catch (Exception exception) {
            LOGGER.error("Unable to save viewport screenshot for scenario: {}", scenarioName, exception);
        }
    }

    private static void attachFullPageScreenshot(Scenario scenario, WebDriver driver) {
        try {
            byte[] fullPageScreenshot = ScreenshotUtils.captureFullPageAsBytes(driver);
            scenario.attach(fullPageScreenshot, "image/png", "failure-fullpage");
        } catch (Exception exception) {
            LOGGER.error("Unable to attach full-page screenshot for scenario: {}", scenario.getName(), exception);
        }
    }

    private static void saveFullPageScreenshot(WebDriver driver, String scenarioName) {
        try {
            String fullPagePath = ScreenshotUtils.captureFullPageToFile(driver, scenarioName + "_fullpage");
            LOGGER.error("Scenario failed. Full-page screenshot saved to: {}", fullPagePath);
        } catch (Exception exception) {
            LOGGER.error("Unable to save full-page screenshot for scenario: {}", scenarioName, exception);
        }
    }
}

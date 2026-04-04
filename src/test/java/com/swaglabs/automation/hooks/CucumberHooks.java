package com.swaglabs.automation.hooks;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.context.TestContext;
import com.swaglabs.automation.driver.DriverFactory;
import com.swaglabs.automation.driver.DriverManager;
import com.swaglabs.automation.reporting.AllureEnvironmentWriter;
import com.swaglabs.automation.reporting.FailureArtifactsCollector;
import com.swaglabs.automation.utils.WaitUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CucumberHooks {

    private static final Logger LOGGER = LogManager.getLogger(CucumberHooks.class);
    private final TestContext testContext;

    public CucumberHooks(TestContext testContext) {
        this.testContext = testContext;
    }

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        LOGGER.info("Starting scenario: {} | tags={}", scenario.getName(), scenario.getSourceTagNames());
        ExecutionConfig executionConfig = ExecutionConfig.current();
        AllureEnvironmentWriter.write();
        WebDriver driver = DriverFactory.createDriver();
        testContext.setDriver(driver);
        CloudSessionAnnotator.annotateSessionName(scenario, driver, executionConfig);
        driver.get(executionConfig.getBaseUrl());
        WaitUtils.waitUntilPageStable(driver, By.id("login-button"));
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        WebDriver driver = DriverManager.hasDriver() ? DriverManager.getDriver() : null;
        ExecutionConfig executionConfig = ExecutionConfig.current();
        try {
            if (scenario.isFailed() && driver != null) {
                FailureArtifactsCollector.attachFailureArtifacts(scenario, driver, executionConfig);
            }
            if (driver != null) {
                CloudSessionAnnotator.annotateSessionResult(scenario, driver, executionConfig);
            }
        } finally {
            DriverManager.unload();
            testContext.clear();
            LOGGER.info("Finished scenario: {}", scenario.getName());
        }
    }
}

package com.swaglabs.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "@target/failed-scenarios.txt",
        glue = {"com.swaglabs.automation.stepdefinitions", "com.swaglabs.automation.hooks"},
        plugin = {
                "pretty",
                "html:target/rerun-cucumber-reports/Cucumber.html",
                "json:target/rerun-cucumber-reports/Cucumber.json",
                "junit:target/rerun-cucumber-reports/Cucumber.xml",
                "timeline:target/rerun-cucumber-reports/timeline",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true,
        publish = false
)
public class RunFailedScenariosSerial extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}

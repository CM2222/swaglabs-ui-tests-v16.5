package com.swaglabs.automation.config;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ConfigManagerTest {

    @BeforeMethod
    public void setUp() {
        System.setProperty("env", "qa");
        clearManagedProperties();
        ConfigManager.resetForTests();
    }

    @AfterMethod
    public void tearDown() {
        clearManagedProperties();
        System.clearProperty("env");
        ConfigManager.resetForTests();
    }

    @Test
    public void shouldAllowSystemPropertyToOverridePropertyFileValue() {
        System.setProperty("baseUrl", "https://override.example/");
        ConfigManager.reload();

        Assert.assertEquals(ConfigManager.get("baseUrl"), "https://override.example/");
    }

    @Test
    public void shouldReloadUpdatedSystemPropertyValues() {
        System.setProperty("browser", "firefox");
        ConfigManager.reload();
        Assert.assertEquals(ConfigManager.get("browser"), "firefox");

        System.setProperty("browser", "edge");
        ConfigManager.reload();
        Assert.assertEquals(ConfigManager.get("browser"), "edge");
    }

    @Test
    public void shouldResetExecutionConfigCacheWhenReloading() {
        System.setProperty("browser", "chrome");
        ConfigManager.reload();
        Assert.assertEquals(ExecutionConfig.current().getBrowserType().name(), "CHROME");

        System.setProperty("browser", "firefox");
        ConfigManager.reload();
        Assert.assertEquals(ExecutionConfig.current().getBrowserType().name(), "FIREFOX");
    }

    private void clearManagedProperties() {
        System.clearProperty("baseUrl");
        System.clearProperty("browser");
    }
}

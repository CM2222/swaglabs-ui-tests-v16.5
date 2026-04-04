package com.swaglabs.automation.driver;

import com.swaglabs.automation.config.ConfigManager;
import com.swaglabs.automation.config.ExecutionConfig;
import org.openqa.selenium.MutableCapabilities;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Map;

public class DriverOptionsFactoryTest {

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
    public void shouldNotApplyRemoteSessionNameCapabilitiesForLocalExecution() {
        System.setProperty("browser", "chrome");
        System.setProperty("execution.mode", "local");
        System.setProperty("remote.session.name", "Local smoke run");
        ConfigManager.reload();

        MutableCapabilities capabilities = DriverOptionsFactory.getOptions(ExecutionConfig.current());

        Assert.assertNull(capabilities.getCapability("name"));
        Assert.assertNull(capabilities.getCapability("se:name"));
    }

    @Test
    public void shouldApplyBrowserStackCapabilitiesFromTypedConfig() {
        System.setProperty("browser", "chrome");
        System.setProperty("execution.mode", "cloud");
        System.setProperty("remote.provider", "browserstack");
        System.setProperty("remote.os", "Windows");
        System.setProperty("remote.os.version", "11");
        System.setProperty("remote.project.name", "Project Atlas");
        System.setProperty("remote.build.name", "Build 19");
        System.setProperty("remote.session.name", "Checkout suite");
        System.setProperty("browser.version", "latest");
        System.setProperty("platform.name", "Windows 11");
        System.setProperty("accept.insecure.certs", "true");
        System.setProperty("browserstack.local", "true");
        ConfigManager.reload();

        MutableCapabilities capabilities = DriverOptionsFactory.getOptions(ExecutionConfig.current());

        Assert.assertEquals(capabilities.getCapability("browserVersion"), "latest");
        Assert.assertEquals(String.valueOf(capabilities.getCapability("platformName")), "Windows 11");
        Assert.assertNull(capabilities.getCapability("name"));
        Assert.assertEquals(capabilities.getCapability("se:name"), "Checkout suite");
        Assert.assertEquals(capabilities.getCapability("acceptInsecureCerts"), Boolean.TRUE);

        Map<?, ?> browserStackOptions = (Map<?, ?>) capabilities.getCapability("bstack:options");
        Assert.assertNotNull(browserStackOptions);
        Assert.assertEquals(browserStackOptions.get("os"), "Windows");
        Assert.assertEquals(browserStackOptions.get("osVersion"), "11");
        Assert.assertEquals(browserStackOptions.get("projectName"), "Project Atlas");
        Assert.assertEquals(browserStackOptions.get("buildName"), "Build 19");
        Assert.assertEquals(browserStackOptions.get("sessionName"), "Checkout suite");
        Assert.assertEquals(browserStackOptions.get("local"), "true");
    }

    @Test
    public void shouldApplySauceLabsCapabilitiesFromTypedConfig() {
        System.setProperty("browser", "chrome");
        System.setProperty("execution.mode", "cloud");
        System.setProperty("remote.provider", "saucelabs");
        System.setProperty("remote.build.name", "Build 24");
        System.setProperty("remote.session.name", "Inventory suite");
        System.setProperty("remote.websocket.enabled", "true");
        ConfigManager.reload();

        MutableCapabilities capabilities = DriverOptionsFactory.getOptions(ExecutionConfig.current());

        Assert.assertNull(capabilities.getCapability("name"));
        Assert.assertEquals(capabilities.getCapability("se:name"), "Inventory suite");
        Assert.assertEquals(capabilities.getCapability("webSocketUrl"), Boolean.TRUE);

        Map<?, ?> sauceOptions = (Map<?, ?>) capabilities.getCapability("sauce:options");
        Assert.assertNotNull(sauceOptions);
        Assert.assertEquals(sauceOptions.get("build"), "Build 24");
        Assert.assertEquals(sauceOptions.get("name"), "Inventory suite");
    }

    private void clearManagedProperties() {
        System.clearProperty("browser");
        System.clearProperty("execution.mode");
        System.clearProperty("remote.provider");
        System.clearProperty("remote.os");
        System.clearProperty("remote.os.version");
        System.clearProperty("remote.project.name");
        System.clearProperty("remote.build.name");
        System.clearProperty("remote.session.name");
        System.clearProperty("browser.version");
        System.clearProperty("platform.name");
        System.clearProperty("accept.insecure.certs");
        System.clearProperty("browserstack.local");
        System.clearProperty("remote.websocket.enabled");
    }
}

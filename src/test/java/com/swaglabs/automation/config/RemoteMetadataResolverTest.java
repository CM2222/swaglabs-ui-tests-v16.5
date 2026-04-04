package com.swaglabs.automation.config;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class RemoteMetadataResolverTest {

    @BeforeMethod
    public void setUp() {
        System.setProperty("env", "qa");
        System.clearProperty("remote.build.name");
        System.clearProperty("remote.session.name");
        ConfigManager.resetForTests();
    }

    @AfterMethod
    public void tearDown() {
        System.clearProperty("env");
        System.clearProperty("remote.build.name");
        System.clearProperty("remote.session.name");
        ConfigManager.resetForTests();
    }

    @Test
    public void shouldPreferConfiguredRemoteBuildName() {
        System.setProperty("remote.build.name", "Configured Build");
        ConfigManager.reload();

        Assert.assertTrue(RemoteMetadataResolver.resolveRemoteBuildName().isPresent());
        Assert.assertEquals(RemoteMetadataResolver.resolveRemoteBuildName().get(), "Configured Build");
    }

    @Test
    public void shouldPreferConfiguredRemoteSessionName() {
        System.setProperty("remote.session.name", "Configured Session");
        ConfigManager.reload();

        Assert.assertTrue(RemoteMetadataResolver.resolveRemoteSessionName().isPresent());
        Assert.assertEquals(RemoteMetadataResolver.resolveRemoteSessionName().get(), "Configured Session");
    }
}

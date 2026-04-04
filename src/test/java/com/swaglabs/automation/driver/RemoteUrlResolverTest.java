package com.swaglabs.automation.driver;

import com.swaglabs.automation.config.RemoteConfig;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RemoteUrlResolverTest {

    @Test
    public void shouldPreferExplicitRemoteUrlWhenProvided() {
        RemoteConfig remoteConfig = new RemoteConfig(
                "http://localhost:4444",
                "https://remote.example/wd/hub",
                "browserstack",
                "",
                "",
                false,
                "",
                "",
                false,
                "",
                "",
                "",
                false,
                false,
                "https://ondemand.us-west-1.saucelabs.com:443/wd/hub",
                "user",
                "key",
                "",
                ""
        );

        Assert.assertEquals(RemoteUrlResolver.resolveCloudUrl(remoteConfig), "https://remote.example/wd/hub");
    }

    @Test
    public void shouldBuildBrowserStackUrlFromConfiguredCredentials() {
        RemoteConfig remoteConfig = new RemoteConfig(
                "http://localhost:4444",
                "",
                "browserstack",
                "",
                "",
                false,
                "",
                "",
                false,
                "",
                "",
                "",
                false,
                false,
                "https://ondemand.us-west-1.saucelabs.com:443/wd/hub",
                "bs-user",
                "bs-key",
                "",
                ""
        );

        Assert.assertEquals(RemoteUrlResolver.resolveCloudUrl(remoteConfig),
                "https://bs-user:bs-key@hub.browserstack.com/wd/hub");
    }

    @Test
    public void shouldBuildSauceLabsUrlFromConfiguredCredentials() {
        RemoteConfig remoteConfig = new RemoteConfig(
                "http://localhost:4444",
                "",
                "saucelabs",
                "",
                "",
                false,
                "",
                "",
                false,
                "",
                "",
                "",
                false,
                false,
                "https://ondemand.eu-central-1.saucelabs.com:443/wd/hub",
                "",
                "",
                "sauce-user",
                "sauce-key"
        );

        Assert.assertEquals(RemoteUrlResolver.resolveCloudUrl(remoteConfig),
                "https://sauce-user:sauce-key@ondemand.eu-central-1.saucelabs.com:443/wd/hub");
    }
}

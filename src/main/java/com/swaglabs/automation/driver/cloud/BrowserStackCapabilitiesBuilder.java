package com.swaglabs.automation.driver.cloud;

import com.swaglabs.automation.config.RemoteConfig;
import org.openqa.selenium.MutableCapabilities;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class BrowserStackCapabilitiesBuilder {

    private BrowserStackCapabilitiesBuilder() {
    }

    public static void apply(MutableCapabilities options,
                             RemoteConfig remoteConfig,
                             Optional<String> remoteBuildName,
                             Optional<String> remoteSessionName) {
        Map<String, Object> browserStackOptions = new HashMap<String, Object>();
        putIfPresent(browserStackOptions, "os", remoteConfig.getRemoteOs());
        putIfPresent(browserStackOptions, "osVersion", remoteConfig.getRemoteOsVersion());
        putIfPresent(browserStackOptions, "projectName", remoteConfig.getRemoteProjectName());
        putIfPresent(browserStackOptions, "buildName", remoteBuildName);
        putIfPresent(browserStackOptions, "sessionName", remoteSessionName);
        if (remoteConfig.isBrowserStackLocal()) {
            browserStackOptions.put("local", "true");
        }
        if (!browserStackOptions.isEmpty()) {
            options.setCapability("bstack:options", browserStackOptions);
        }
    }

    private static void putIfPresent(Map<String, Object> targetMap, String targetKey, Optional<String> value) {
        if (value.isPresent()) {
            targetMap.put(targetKey, value.get());
        }
    }
}

package com.swaglabs.automation.driver.cloud;

import com.swaglabs.automation.config.RemoteConfig;
import org.openqa.selenium.MutableCapabilities;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SauceLabsCapabilitiesBuilder {

    private SauceLabsCapabilitiesBuilder() {
    }

    public static void apply(MutableCapabilities options,
                             RemoteConfig remoteConfig,
                             Optional<String> remoteBuildName,
                             Optional<String> remoteSessionName) {
        Map<String, Object> sauceOptions = new HashMap<String, Object>();
        putIfPresent(sauceOptions, "build", remoteBuildName);
        putIfPresent(sauceOptions, "name", remoteSessionName);
        if (remoteConfig.isRemoteWebSocketEnabled()) {
            options.setCapability("webSocketUrl", true);
        }
        if (!sauceOptions.isEmpty()) {
            options.setCapability("sauce:options", sauceOptions);
        }
    }

    private static void putIfPresent(Map<String, Object> targetMap, String targetKey, Optional<String> value) {
        if (value.isPresent()) {
            targetMap.put(targetKey, value.get());
        }
    }
}

package com.swaglabs.automation.config;

public final class WaitConfig {

    private final int explicitWaitSeconds;
    private final int pollingMillis;
    private final int debugDelayMillis;

    public WaitConfig(int explicitWaitSeconds, int pollingMillis, int debugDelayMillis) {
        this.explicitWaitSeconds = explicitWaitSeconds;
        this.pollingMillis = pollingMillis;
        this.debugDelayMillis = debugDelayMillis;
    }

    public int getExplicitWaitSeconds() {
        return explicitWaitSeconds;
    }

    public int getPollingMillis() {
        return pollingMillis;
    }

    public int getDebugDelayMillis() {
        return debugDelayMillis;
    }
}

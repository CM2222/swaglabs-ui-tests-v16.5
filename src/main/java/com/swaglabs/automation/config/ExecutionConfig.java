package com.swaglabs.automation.config;

import com.swaglabs.automation.enums.BrowserType;
import com.swaglabs.automation.enums.ExecutionMode;

public final class ExecutionConfig {

    private static volatile ExecutionConfig cachedInstance;

    private final String environmentName;
    private final String baseUrl;
    private final BrowserType browserType;
    private final ExecutionMode executionMode;
    private final boolean headless;
    private final int pageLoadTimeoutSeconds;
    private final int browserWindowWidth;
    private final int browserWindowHeight;
    private final boolean captureBrowserConsoleLogsOnFailure;
    private final String failureScreenshotStrategy;
    private final WaitConfig waitConfig;
    private final RemoteConfig remoteConfig;

    private ExecutionConfig(String environmentName,
                            String baseUrl,
                            BrowserType browserType,
                            ExecutionMode executionMode,
                            boolean headless,
                            int pageLoadTimeoutSeconds,
                            int browserWindowWidth,
                            int browserWindowHeight,
                            boolean captureBrowserConsoleLogsOnFailure,
                            String failureScreenshotStrategy,
                            WaitConfig waitConfig,
                            RemoteConfig remoteConfig) {
        this.environmentName = environmentName;
        this.baseUrl = baseUrl;
        this.browserType = browserType;
        this.executionMode = executionMode;
        this.headless = headless;
        this.pageLoadTimeoutSeconds = pageLoadTimeoutSeconds;
        this.browserWindowWidth = browserWindowWidth;
        this.browserWindowHeight = browserWindowHeight;
        this.captureBrowserConsoleLogsOnFailure = captureBrowserConsoleLogsOnFailure;
        this.failureScreenshotStrategy = failureScreenshotStrategy;
        this.waitConfig = waitConfig;
        this.remoteConfig = remoteConfig;
    }

    public static ExecutionConfig current() {
        ExecutionConfig localReference = cachedInstance;
        if (localReference == null) {
            synchronized (ExecutionConfig.class) {
                localReference = cachedInstance;
                if (localReference == null) {
                    localReference = load();
                    cachedInstance = localReference;
                }
            }
        }
        return localReference;
    }

    public static synchronized void clearCachedInstance() {
        cachedInstance = null;
    }

    private static ExecutionConfig load() {
        WaitConfig waitConfig = new WaitConfig(
                ConfigManager.getInt("explicit.wait.seconds", FrameworkConstants.DEFAULT_EXPLICIT_WAIT_SECONDS),
                ConfigManager.getInt("wait.polling.millis", FrameworkConstants.DEFAULT_WAIT_POLLING_MILLIS),
                ConfigManager.getInt("debug.delay.millis", 0)
        );

        RemoteConfig remoteConfig = new RemoteConfig(
                ConfigManager.getOrDefault("grid.url", FrameworkConstants.DEFAULT_GRID_URL),
                ConfigManager.getOrDefault("remote.url", ""),
                ConfigManager.getOrDefault("remote.provider", ""),
                ConfigManager.getOrDefault("browser.version", ""),
                ConfigManager.getOrDefault("platform.name", ""),
                ConfigManager.getBoolean("accept.insecure.certs", false),
                ConfigManager.getOrDefault("browser.binary.path", ""),
                ConfigManager.getOrDefault("chromium.remote.allow.origins", ""),
                ConfigManager.getBoolean("chromium.exclude.enable.automation.switch", false),
                ConfigManager.getOrDefault("remote.os", ""),
                ConfigManager.getOrDefault("remote.os.version", ""),
                ConfigManager.getOrDefault("remote.project.name", ""),
                ConfigManager.getBoolean("browserstack.local", false),
                ConfigManager.getBoolean("remote.websocket.enabled", false),
                ConfigManager.getOrDefault("sauce.region.url", "https://ondemand.us-west-1.saucelabs.com:443/wd/hub"),
                ConfigManager.getOrDefault("browserstack.username", ""),
                ConfigManager.getOrDefault("browserstack.access.key", ""),
                ConfigManager.getOrDefault("sauce.username", ""),
                ConfigManager.getOrDefault("sauce.access.key", "")
        );

        return new ExecutionConfig(
                ConfigManager.getOrDefault("env", FrameworkConstants.DEFAULT_ENV),
                ConfigManager.getOrDefault("baseUrl", FrameworkConstants.DEFAULT_BASE_URL),
                BrowserType.from(ConfigManager.getOrDefault("browser", FrameworkConstants.DEFAULT_BROWSER)),
                ExecutionMode.from(ConfigManager.getOrDefault("execution.mode", FrameworkConstants.DEFAULT_EXECUTION_MODE)),
                ConfigManager.getBoolean("headless", false),
                ConfigManager.getInt("page.load.timeout.seconds", FrameworkConstants.DEFAULT_PAGE_LOAD_TIMEOUT_SECONDS),
                ConfigManager.getInt("browser.window.width", FrameworkConstants.DEFAULT_BROWSER_WINDOW_WIDTH),
                ConfigManager.getInt("browser.window.height", FrameworkConstants.DEFAULT_BROWSER_WINDOW_HEIGHT),
                ConfigManager.getBoolean("capture.browser.console.logs.on.failure", true),
                ConfigManager.getOrDefault("failure.screenshot.strategy", "viewport").trim().toLowerCase(),
                waitConfig,
                remoteConfig
        );
    }

    public String getEnvironmentName() {
        return environmentName;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public BrowserType getBrowserType() {
        return browserType;
    }

    public ExecutionMode getExecutionMode() {
        return executionMode;
    }

    public boolean isHeadless() {
        return headless;
    }

    public int getPageLoadTimeoutSeconds() {
        return pageLoadTimeoutSeconds;
    }

    public int getBrowserWindowWidth() {
        return browserWindowWidth;
    }

    public int getBrowserWindowHeight() {
        return browserWindowHeight;
    }

    public boolean isCaptureBrowserConsoleLogsOnFailure() {
        return captureBrowserConsoleLogsOnFailure;
    }

    public String getFailureScreenshotStrategy() {
        return failureScreenshotStrategy;
    }

    public WaitConfig getWaitConfig() {
        return waitConfig;
    }

    public RemoteConfig getRemoteConfig() {
        return remoteConfig;
    }

    public boolean isCloudExecution() {
        return executionMode == ExecutionMode.CLOUD;
    }
}

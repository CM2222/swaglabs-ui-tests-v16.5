package com.swaglabs.automation.config;

public final class FrameworkConstants {

    public static final String CONFIG_FOLDER = "config/";
    public static final String DEFAULT_ENV = "qa";
    public static final String DEFAULT_BASE_URL = "https://www.saucedemo.com/";
    public static final String DEFAULT_BROWSER = "chrome";
    public static final String DEFAULT_EXECUTION_MODE = "local";
    public static final String DEFAULT_GRID_URL = "http://localhost:4444";
    public static final int DEFAULT_EXPLICIT_WAIT_SECONDS = 15;
    public static final int DEFAULT_PAGE_LOAD_TIMEOUT_SECONDS = 30;
    public static final int DEFAULT_WAIT_POLLING_MILLIS = 200;
    public static final int DEFAULT_BROWSER_WINDOW_WIDTH = 1440;
    public static final int DEFAULT_BROWSER_WINDOW_HEIGHT = 900;
    public static final String SCREENSHOT_FOLDER = "target/screenshots/";
    public static final String VIEWPORT_SCREENSHOT_FOLDER = SCREENSHOT_FOLDER + "viewport/";
    public static final String ELEMENT_SCREENSHOT_FOLDER = SCREENSHOT_FOLDER + "element/";
    public static final String FULL_PAGE_SCREENSHOT_FOLDER = SCREENSHOT_FOLDER + "fullpage/";
    public static final String ALLURE_RESULTS_FOLDER = "target/allure-results/";

    private FrameworkConstants() {
    }
}

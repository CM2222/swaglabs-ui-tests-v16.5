package com.swaglabs.automation.driver;

import com.swaglabs.automation.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per thread.
 *
 * ThreadLocal is essential for parallel execution. Without it, two scenarios
 * could try to use the same driver at the same time and interfere with each
 * other.
 */
public final class DriverManager {

    private static final Logger LOGGER = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<WebDriver>();

    private DriverManager() {
        // Utility class
    }

    public static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new FrameworkException("No WebDriver found for the current thread.");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void unload() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (Exception exception) {
            LOGGER.warn("WebDriver quit raised an exception during cleanup. Continuing thread cleanup.", exception);
        } finally {
            DRIVER.remove();
        }
    }
}

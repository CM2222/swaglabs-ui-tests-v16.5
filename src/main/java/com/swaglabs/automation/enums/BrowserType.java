package com.swaglabs.automation.enums;

import com.swaglabs.automation.exceptions.FrameworkException;

/**
 * Supported browsers for this framework.
 *
 * Safari is included because the end user runs on macOS and it is useful to
 * understand that Safari automation works slightly differently from Chrome/
 * Firefox/Edge. Selenium ships Safari support through Apple's built-in driver.
 */
public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE,
    SAFARI;

    public static BrowserType from(String value) {
        try {
            return BrowserType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new FrameworkException(
                    "Unsupported browser: " + value + ". Supported browsers are chrome, firefox, edge, safari.",
                    exception
            );
        }
    }
}

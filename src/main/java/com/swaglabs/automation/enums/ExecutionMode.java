package com.swaglabs.automation.enums;

import com.swaglabs.automation.exceptions.FrameworkException;

/**
 * LOCAL = run on the machine where Maven is executed.
 * GRID  = run on a Selenium Grid URL, usually self-hosted or Docker based.
 * CLOUD = run on a remote vendor grid such as BrowserStack or Sauce Labs.
 */
public enum ExecutionMode {
    LOCAL,
    GRID,
    CLOUD;

    public static ExecutionMode from(String value) {
        try {
            return ExecutionMode.valueOf(value.trim().toUpperCase().replace('-', '_'));
        } catch (IllegalArgumentException exception) {
            throw new FrameworkException(
                    "Unsupported execution mode: " + value + ". Supported modes are local, grid, cloud.",
                    exception
            );
        }
    }
}

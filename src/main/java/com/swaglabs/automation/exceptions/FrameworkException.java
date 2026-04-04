package com.swaglabs.automation.exceptions;

/**
 * Simple runtime exception used when the framework detects a configuration
 * or execution problem that should stop the current test immediately.
 */
public class FrameworkException extends RuntimeException {

    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}

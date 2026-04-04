package com.swaglabs.automation.config;

import com.swaglabs.automation.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

public final class ConfigManager {

    private static final Logger LOGGER = LogManager.getLogger(ConfigManager.class);
    private static final Properties PROPERTIES = new Properties();
    private static volatile boolean loaded;

    private ConfigManager() {
    }

    private static synchronized void loadPropertiesIfRequired() {
        if (loaded) {
            return;
        }

        String environment = resolveEnvironmentName();
        String fileName = FrameworkConstants.CONFIG_FOLDER + environment + ".properties";

        try (InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(fileName)) {
            if (Objects.isNull(inputStream)) {
                throw new FrameworkException("Could not find configuration file on classpath: " + fileName);
            }
            PROPERTIES.clear();
            PROPERTIES.load(inputStream);
            loaded = true;
            LOGGER.info("Loaded configuration for environment: {} from {}", environment, fileName);
        } catch (IOException exception) {
            throw new FrameworkException("Unable to load configuration file: " + fileName, exception);
        }
    }

    public static String get(String key) {
        String value = resolveNullable(key);
        if (value == null || value.isBlank()) {
            throw new FrameworkException("Missing configuration value for key: " + key);
        }
        return value.trim();
    }

    public static Optional<String> getOptional(String key) {
        String value = resolveNullable(key);
        if (value == null) {
            return Optional.empty();
        }

        String trimmedValue = value.trim();
        if (trimmedValue.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(trimmedValue);
    }

    public static String getOrDefault(String key, String defaultValue) {
        Optional<String> optionalValue = getOptional(key);
        if (optionalValue.isPresent()) {
            return optionalValue.get();
        }
        return defaultValue;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(getOrDefault(key, String.valueOf(defaultValue)));
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getOrDefault(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException exception) {
            throw new FrameworkException("Configuration value for key '" + key + "' is not a valid integer.", exception);
        }
    }

    public static synchronized void reload() {
        PROPERTIES.clear();
        loaded = false;
        ExecutionConfig.clearCachedInstance();
    }

    public static synchronized void resetForTests() {
        reload();
    }

    private static String resolveNullable(String key) {
        loadPropertiesIfRequired();

        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String environmentValue = System.getenv(toEnvironmentVariableName(key));
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        return PROPERTIES.getProperty(key);
    }

    private static String resolveEnvironmentName() {
        String systemEnvironment = System.getProperty("env");
        if (systemEnvironment != null && !systemEnvironment.isBlank()) {
            return normaliseEnvironmentName(systemEnvironment);
        }

        String environmentVariable = System.getenv("ENV");
        if (environmentVariable != null && !environmentVariable.isBlank()) {
            return normaliseEnvironmentName(environmentVariable);
        }

        return FrameworkConstants.DEFAULT_ENV;
    }

    private static String normaliseEnvironmentName(String environment) {
        return environment.trim().toLowerCase();
    }

    private static String toEnvironmentVariableName(String key) {
        return key.trim().toUpperCase().replace('.', '_').replace('-', '_');
    }
}

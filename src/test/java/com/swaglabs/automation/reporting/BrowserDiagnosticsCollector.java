package com.swaglabs.automation.reporting;

import com.swaglabs.automation.config.ExecutionConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;

/**
 * Collects browser-console diagnostics on failure for drivers that expose the browser log type.
 */
public final class BrowserDiagnosticsCollector {

    private static final Logger LOGGER = LogManager.getLogger(BrowserDiagnosticsCollector.class);
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
                    .withZone(ZoneId.systemDefault());
    private static final int MAX_LOG_ENTRIES = 200;

    private BrowserDiagnosticsCollector() {
        // Utility class
    }

    public static BrowserDiagnostics collect(WebDriver driver, ExecutionConfig executionConfig) {
        if (!executionConfig.isCaptureBrowserConsoleLogsOnFailure()) {
            return BrowserDiagnostics.empty();
        }

        try {
            Set<String> availableLogTypes = driver.manage().logs().getAvailableLogTypes();
            if (availableLogTypes == null || !availableLogTypes.contains(LogType.BROWSER)) {
                return BrowserDiagnostics.empty();
            }

            LogEntries browserEntries = driver.manage().logs().get(LogType.BROWSER);
            List<LogEntry> allEntries = browserEntries.getAll();
            if (allEntries == null || allEntries.isEmpty()) {
                return BrowserDiagnostics.empty();
            }

            List<LogEntry> tailEntries = keepLastEntries(allEntries, MAX_LOG_ENTRIES);
            String allLogText = formatEntries(tailEntries, allEntries.size() > tailEntries.size(), "Browser console log");
            String javascriptErrorText = formatLikelyJavascriptErrors(tailEntries);

            return new BrowserDiagnostics(
                    optionalOfText(allLogText),
                    optionalOfText(javascriptErrorText)
            );
        } catch (Exception exception) {
            LOGGER.warn("Unable to collect browser console diagnostics.", exception);
            return BrowserDiagnostics.empty();
        }
    }

    private static List<LogEntry> keepLastEntries(List<LogEntry> sourceEntries, int maxEntries) {
        int size = sourceEntries.size();
        if (size <= maxEntries) {
            return new ArrayList<LogEntry>(sourceEntries);
        }

        List<LogEntry> tailEntries = new ArrayList<LogEntry>();
        for (int index = size - maxEntries; index < size; index++) {
            tailEntries.add(sourceEntries.get(index));
        }
        return tailEntries;
    }

    private static String formatEntries(List<LogEntry> entries, boolean truncated, String title) {
        StringBuilder builder = new StringBuilder();
        builder.append(title).append(System.lineSeparator());
        if (truncated) {
            builder.append("Showing the last ")
                    .append(entries.size())
                    .append(" entries captured before failure.")
                    .append(System.lineSeparator())
                    .append(System.lineSeparator());
        }

        for (LogEntry entry : entries) {
            builder.append(TIMESTAMP_FORMATTER.format(Instant.ofEpochMilli(entry.getTimestamp())))
                    .append(" | ")
                    .append(entry.getLevel())
                    .append(" | ")
                    .append(entry.getMessage())
                    .append(System.lineSeparator());
        }
        return builder.toString().trim();
    }

    private static String formatLikelyJavascriptErrors(List<LogEntry> entries) {
        List<LogEntry> likelyJavascriptErrors = new ArrayList<LogEntry>();
        for (LogEntry entry : entries) {
            if (isLikelyJavascriptError(entry)) {
                likelyJavascriptErrors.add(entry);
            }
        }

        if (likelyJavascriptErrors.isEmpty()) {
            return "";
        }
        return formatEntries(likelyJavascriptErrors, false, "Likely JavaScript errors");
    }

    private static boolean isLikelyJavascriptError(LogEntry entry) {
        Level level = entry.getLevel();
        String message = entry.getMessage();
        String normalisedMessage = message == null ? "" : message.toLowerCase();

        if (level != null && level.intValue() >= Level.SEVERE.intValue()) {
            return true;
        }

        return normalisedMessage.contains("uncaught")
                || normalisedMessage.contains("javascript error")
                || normalisedMessage.contains("typeerror")
                || normalisedMessage.contains("referenceerror")
                || normalisedMessage.contains("syntaxerror")
                || normalisedMessage.contains("rangeerror")
                || normalisedMessage.contains("securityerror")
                || normalisedMessage.contains("unhandled promise rejection")
                || normalisedMessage.contains("failed to load resource");
    }

    private static Optional<String> optionalOfText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(text);
    }

    public static final class BrowserDiagnostics {

        private final Optional<String> browserConsoleLog;
        private final Optional<String> likelyJavascriptErrors;

        private BrowserDiagnostics(Optional<String> browserConsoleLog, Optional<String> likelyJavascriptErrors) {
            this.browserConsoleLog = browserConsoleLog;
            this.likelyJavascriptErrors = likelyJavascriptErrors;
        }

        public static BrowserDiagnostics empty() {
            return new BrowserDiagnostics(Optional.empty(), Optional.empty());
        }

        public Optional<String> getBrowserConsoleLog() {
            return browserConsoleLog;
        }

        public Optional<String> getLikelyJavascriptErrors() {
            return likelyJavascriptErrors;
        }
    }
}

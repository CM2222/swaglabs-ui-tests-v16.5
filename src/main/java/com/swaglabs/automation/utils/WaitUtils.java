package com.swaglabs.automation.utils;

import com.swaglabs.automation.config.ExecutionConfig;
import com.swaglabs.automation.config.WaitConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WaitUtils {

    private WaitUtils() {
    }

    private static WebDriverWait webDriverWait(WebDriver driver) {
        WaitConfig waitConfig = ExecutionConfig.current().getWaitConfig();
        WebDriverWait driverWait = new WebDriverWait(
                driver,
                Duration.ofSeconds(waitConfig.getExplicitWaitSeconds())
        );
        driverWait.pollingEvery(Duration.ofMillis(waitConfig.getPollingMillis()));
        driverWait.ignoring(StaleElementReferenceException.class);
        return driverWait;
    }

    public static WebElement untilVisible(WebDriver driver, WebElement element) {
        return webDriverWait(driver).until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement untilVisible(WebDriver driver, By locator) {
        return webDriverWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static List<WebElement> untilAllVisible(WebDriver driver, By locator) {
        return webDriverWait(driver).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static WebElement untilClickable(WebDriver driver, WebElement element) {
        return webDriverWait(driver).until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement untilClickable(WebDriver driver, By locator) {
        return webDriverWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean untilInvisible(WebDriver driver, By locator) {
        return webDriverWait(driver).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean untilTextPresent(WebDriver driver, WebElement element, String text) {
        return webDriverWait(driver).until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    public static boolean untilUrlContains(WebDriver driver, String partialUrl) {
        return webDriverWait(driver).until(ExpectedConditions.urlContains(partialUrl));
    }

    public static void untilSelectedOptionText(WebDriver driver, By selectLocator, String expectedVisibleText) {
        webDriverWait(driver).until(selectedOptionTextIs(selectLocator, expectedVisibleText));
    }

    public static void waitUntilTextListStabilizes(WebDriver driver, By locator) {
        webDriverWait(driver).until(textListStable(locator));
    }

    public static void clickWhenReady(WebDriver driver, WebElement element) {
        untilClickable(driver, element).click();
        applyConfiguredDelay();
    }

    public static void clickWhenReady(WebDriver driver, By locator) {
        untilClickable(driver, locator).click();
        applyConfiguredDelay();
    }

    public static void typeWhenVisible(WebDriver driver, WebElement element, String value) {
        WebElement visibleElement = untilVisible(driver, element);
        visibleElement.clear();
        if (value != null && !value.isEmpty()) {
            visibleElement.sendKeys(value);
        }
        applyConfiguredDelay();
    }

    public static void typeWhenVisible(WebDriver driver, By locator, String value) {
        WebElement visibleElement = untilVisible(driver, locator);
        visibleElement.clear();
        if (value != null && !value.isEmpty()) {
            visibleElement.sendKeys(value);
        }
        applyConfiguredDelay();
    }

    public static void waitForDocumentReady(WebDriver driver) {
        webDriverWait(driver).until(documentReady(driver));
        applyConfiguredDelay();
    }

    public static void waitForDocumentReadyAndUrlContains(WebDriver driver, String partialUrl) {
        waitForDocumentReady(driver);
        untilUrlContains(driver, partialUrl);
    }

    public static void waitUntilPageStable(WebDriver driver, By readyLocator) {
        waitForDocumentReady(driver);
        untilVisible(driver, readyLocator);
    }

    public static void waitUntilPageStable(WebDriver driver, By readyLocator, String expectedUrlFragment) {
        waitForDocumentReady(driver);
        if (expectedUrlFragment != null && !expectedUrlFragment.isBlank()) {
            untilUrlContains(driver, expectedUrlFragment);
        }
        untilVisible(driver, readyLocator);
    }

    public static boolean isVisible(WebDriver driver, WebElement element) {
        try {
            untilVisible(driver, element);
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public static boolean isVisible(WebDriver driver, By locator) {
        try {
            untilVisible(driver, locator);
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public static void applyConfiguredDelay() {
        int delayMillis = ExecutionConfig.current().getWaitConfig().getDebugDelayMillis();
        if (delayMillis > 0) {
            sleep(Duration.ofMillis(delayMillis));
        }
    }

    public static void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Thread interrupted during configured delay.", exception);
        }
    }

    private static ExpectedCondition<Boolean> documentReady(final WebDriver driver) {
        return new ExpectedCondition<Boolean>() {
            @Override
            public Boolean apply(WebDriver ignoredDriver) {
                Object readyState = ((JavascriptExecutor) driver).executeScript("return document.readyState");
                return "complete".equals(String.valueOf(readyState));
            }

            @Override
            public String toString() {
                return "document to be in readyState complete";
            }
        };
    }

    private static ExpectedCondition<Boolean> selectedOptionTextIs(final By selectLocator, final String expectedVisibleText) {
        return new ExpectedCondition<Boolean>() {
            @Override
            public Boolean apply(WebDriver driver) {
                WebElement selectElement = driver.findElement(selectLocator);
                Select select = new Select(selectElement);
                String selectedText = select.getFirstSelectedOption().getText().trim();
                return expectedVisibleText.equals(selectedText);
            }

            @Override
            public String toString() {
                return "selected option text to be '" + expectedVisibleText + "' for locator: " + selectLocator;
            }
        };
    }

    private static ExpectedCondition<Boolean> textListStable(final By locator) {
        return new ExpectedCondition<Boolean>() {
            private List<String> previousTexts = Collections.emptyList();
            private int stablePasses;

            @Override
            public Boolean apply(WebDriver driver) {
                List<WebElement> elements = driver.findElements(locator);
                List<String> currentTexts = new ArrayList<String>();
                int index;

                if (elements.isEmpty()) {
                    previousTexts = Collections.emptyList();
                    stablePasses = 0;
                    return false;
                }

                for (index = 0; index < elements.size(); index++) {
                    currentTexts.add(elements.get(index).getText().trim());
                }

                if (currentTexts.equals(previousTexts)) {
                    stablePasses++;
                } else {
                    stablePasses = 0;
                }

                previousTexts = currentTexts;
                return stablePasses >= 1;
            }

            @Override
            public String toString() {
                return "text list to stabilize for locator: " + locator;
            }
        };
    }
}

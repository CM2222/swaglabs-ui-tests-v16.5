package com.swaglabs.automation.pages;

import com.swaglabs.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected void click(By locator) {
        WaitUtils.clickWhenReady(driver, locator);
    }

    protected void type(By locator, String value) {
        WaitUtils.typeWhenVisible(driver, locator, value);
    }

    protected String textOf(By locator) {
        return WaitUtils.untilVisible(driver, locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        return WaitUtils.isVisible(driver, locator);
    }

    protected void waitForDocumentReady() {
        WaitUtils.waitForDocumentReady(driver);
    }

    protected void waitUntilPageReady(By readyLocator) {
        WaitUtils.waitUntilPageStable(driver, readyLocator);
    }

    protected void waitUntilPageReady(By readyLocator, String expectedUrlFragment) {
        WaitUtils.waitUntilPageStable(driver, readyLocator, expectedUrlFragment);
    }

    protected WebElement waitUntilVisible(By locator) {
        return WaitUtils.untilVisible(driver, locator);
    }

    protected void scrollIntoView(By locator) {
        WebElement element = waitUntilVisible(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }
}

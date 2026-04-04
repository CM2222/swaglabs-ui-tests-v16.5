package com.swaglabs.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private static final By PAGE_TITLE = By.className("title");
    private static final By COMPLETE_HEADER = By.className("complete-header");
    private static final By COMPLETE_TEXT = By.className("complete-text");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public CheckoutCompletePage waitUntilLoaded() {
        waitUntilPageReady(PAGE_TITLE, "checkout-complete.html");
        waitUntilVisible(COMPLETE_HEADER);
        return this;
    }

    public boolean isPageDisplayed() {
        waitUntilLoaded();
        return isDisplayed(PAGE_TITLE) && "Checkout: Complete!".equals(textOf(PAGE_TITLE));
    }

    public String getCompletionHeader() {
        waitUntilLoaded();
        return textOf(COMPLETE_HEADER);
    }

    public String getCompletionText() {
        waitUntilLoaded();
        return textOf(COMPLETE_TEXT);
    }
}

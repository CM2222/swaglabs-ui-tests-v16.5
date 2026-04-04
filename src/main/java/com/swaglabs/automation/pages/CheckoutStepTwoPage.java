package com.swaglabs.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutStepTwoPage extends BasePage {

    private static final By PAGE_TITLE = By.className("title");
    private static final By FINISH_BUTTON = By.id("finish");

    public CheckoutStepTwoPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutStepTwoPage waitUntilLoaded() {
        waitUntilPageReady(PAGE_TITLE, "checkout-step-two.html");
        waitUntilVisible(FINISH_BUTTON);
        return this;
    }

    public boolean isPageDisplayed() {
        waitUntilLoaded();
        return isDisplayed(PAGE_TITLE) && "Checkout: Overview".equals(textOf(PAGE_TITLE));
    }

    public void clickFinish() {
        waitUntilLoaded();
        click(FINISH_BUTTON);
    }
}

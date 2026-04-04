package com.swaglabs.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutStepOnePage extends BasePage {

    private static final By PAGE_TITLE = By.className("title");
    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    private final CheckoutStepTwoPage nextStepPage;

    public CheckoutStepOnePage(WebDriver driver) {
        this(driver, null);
    }

    public CheckoutStepOnePage(WebDriver driver, CheckoutStepTwoPage nextStepPage) {
        super(driver);
        this.nextStepPage = nextStepPage;
    }

    public CheckoutStepOnePage waitUntilLoaded() {
        waitUntilPageReady(PAGE_TITLE, "checkout-step-one.html");
        waitUntilVisible(FIRST_NAME);
        return this;
    }

    public boolean isPageDisplayed() {
        waitUntilLoaded();
        return isDisplayed(PAGE_TITLE) && "Checkout: Your Information".equals(textOf(PAGE_TITLE));
    }

    public CheckoutStepTwoPage submitCheckoutInformationExpectingSuccess(String firstName, String lastName, String postalCode) {
        waitUntilLoaded();
        populateCheckoutInformation(firstName, lastName, postalCode);
        clickContinue();

        CheckoutStepTwoPage targetPage = nextStepPage;
        if (targetPage == null) {
            targetPage = new CheckoutStepTwoPage(driver);
        }
        return targetPage.waitUntilLoaded();
    }

    public CheckoutStepOnePage submitCheckoutInformationExpectingValidationError(String firstName, String lastName, String postalCode) {
        waitUntilLoaded();
        populateCheckoutInformation(firstName, lastName, postalCode);
        clickContinue();
        waitUntilVisible(ERROR_MESSAGE);
        return this;
    }

    public String getErrorMessage() {
        waitUntilVisible(ERROR_MESSAGE);
        return textOf(ERROR_MESSAGE);
    }

    private void populateCheckoutInformation(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
    }

    private void clickContinue() {
        click(CONTINUE_BUTTON);
    }
}

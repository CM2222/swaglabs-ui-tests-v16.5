package com.swaglabs.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_TEXT_BOX = By.id("user-name");
    private static final By PASSWORD_TEXT_BOX = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");
    private static final By LOGIN_LOGO = By.className("login_logo");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage waitUntilLoaded() {
        waitUntilPageReady(LOGIN_BUTTON);
        waitUntilVisible(USERNAME_TEXT_BOX);
        return this;
    }

    public void loginAs(String username, String password) {
        waitUntilLoaded();
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        waitUntilVisible(ERROR_MESSAGE);
        return textOf(ERROR_MESSAGE);
    }

    public boolean isPageDisplayed() {
        waitUntilLoaded();
        return isDisplayed(LOGIN_LOGO) && isDisplayed(LOGIN_BUTTON) && isDisplayed(USERNAME_TEXT_BOX);
    }

    public boolean waitUntilDisplayedAfterLogout() {
        waitUntilLoaded();
        return isPageDisplayed();
    }

    private void enterUsername(String username) {
        type(USERNAME_TEXT_BOX, username);
    }

    private void enterPassword(String password) {
        type(PASSWORD_TEXT_BOX, password);
    }

    private void clickLogin() {
        click(LOGIN_BUTTON);
    }
}

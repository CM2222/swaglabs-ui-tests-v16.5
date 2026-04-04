package com.swaglabs.automation.components;

import com.swaglabs.automation.exceptions.FrameworkException;
import com.swaglabs.automation.pages.BasePage;
import com.swaglabs.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class HeaderComponent extends BasePage {

    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By MENU_PANEL_LOGOUT = By.id("logout_sidebar_link");
    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By LOGIN_BUTTON = By.id("login-button");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public HeaderComponent waitUntilReady() {
        waitUntilVisible(MENU_BUTTON);
        waitUntilVisible(CART_LINK);
        return this;
    }

    public void openMenu() {
        waitUntilReady();
        click(MENU_BUTTON);
        waitUntilVisible(MENU_PANEL_LOGOUT);
    }

    public void logout() {
        openMenu();
        click(MENU_PANEL_LOGOUT);
        WaitUtils.waitUntilPageStable(driver, LOGIN_BUTTON, "saucedemo.com");
    }

    public void openCart() {
        waitUntilReady();
        click(CART_LINK);
    }

    public int getCartBadgeCount() {
        waitUntilReady();
        List<WebElement> badges = driver.findElements(CART_BADGE);
        if (badges.isEmpty()) {
            return 0;
        }

        String badgeText = badges.get(0).getText().trim();
        try {
            return Integer.parseInt(badgeText);
        } catch (NumberFormatException exception) {
            throw new FrameworkException("Cart badge text is not a valid integer: '" + badgeText + "'.", exception);
        }
    }
}

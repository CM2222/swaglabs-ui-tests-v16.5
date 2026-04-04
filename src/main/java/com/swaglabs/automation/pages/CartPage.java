package com.swaglabs.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private static final By CART_TITLE = By.className("title");
    private static final By CHECKOUT_BUTTON = By.id("checkout");
    private static final By CART_ITEMS = By.cssSelector(".cart_item");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        waitUntilPageReady(CART_TITLE, "cart.html");
        waitUntilVisible(CHECKOUT_BUTTON);
        return this;
    }

    public boolean isPageDisplayed() {
        waitUntilLoaded();
        return isDisplayed(CART_TITLE) && "Your Cart".equals(textOf(CART_TITLE));
    }

    public int getCartItemCount() {
        waitUntilLoaded();
        return driver.findElements(CART_ITEMS).size();
    }

    public void clickCheckout() {
        waitUntilLoaded();
        click(CHECKOUT_BUTTON);
    }
}

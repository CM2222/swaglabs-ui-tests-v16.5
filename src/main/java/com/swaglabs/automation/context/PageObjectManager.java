package com.swaglabs.automation.context;

import com.swaglabs.automation.pages.CartPage;
import com.swaglabs.automation.pages.CheckoutCompletePage;
import com.swaglabs.automation.pages.CheckoutStepOnePage;
import com.swaglabs.automation.pages.CheckoutStepTwoPage;
import com.swaglabs.automation.pages.InventoryPage;
import com.swaglabs.automation.pages.LoginPage;
import org.openqa.selenium.WebDriver;

/**
 * Scenario-scoped registry for lazily creating and reusing page objects
 * backed by the current scenario WebDriver.
 */
public class PageObjectManager {

    private final WebDriver driver;
    private LoginPage loginPage;
    private InventoryPage inventoryPage;
    private CartPage cartPage;
    private CheckoutStepOnePage checkoutStepOnePage;
    private CheckoutStepTwoPage checkoutStepTwoPage;
    private CheckoutCompletePage checkoutCompletePage;

    public PageObjectManager(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage loginPage() {
        if (loginPage == null) {
            loginPage = new LoginPage(driver);
        }
        return loginPage;
    }

    public InventoryPage inventoryPage() {
        if (inventoryPage == null) {
            inventoryPage = new InventoryPage(driver);
        }
        return inventoryPage;
    }

    public CartPage cartPage() {
        if (cartPage == null) {
            cartPage = new CartPage(driver);
        }
        return cartPage;
    }

    public CheckoutStepOnePage checkoutStepOnePage() {
        if (checkoutStepOnePage == null) {
            checkoutStepOnePage = new CheckoutStepOnePage(driver, checkoutStepTwoPage());
        }
        return checkoutStepOnePage;
    }

    public CheckoutStepTwoPage checkoutStepTwoPage() {
        if (checkoutStepTwoPage == null) {
            checkoutStepTwoPage = new CheckoutStepTwoPage(driver);
        }
        return checkoutStepTwoPage;
    }

    public CheckoutCompletePage checkoutCompletePage() {
        if (checkoutCompletePage == null) {
            checkoutCompletePage = new CheckoutCompletePage(driver);
        }
        return checkoutCompletePage;
    }
}

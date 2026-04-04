package com.swaglabs.automation.workflows;

import com.swaglabs.automation.context.PageObjectManager;
import com.swaglabs.automation.pages.CheckoutCompletePage;
import com.swaglabs.automation.pages.CheckoutStepOnePage;
import com.swaglabs.automation.pages.CheckoutStepTwoPage;

public class CheckoutWorkflow {

    private final PageObjectManager pages;

    public CheckoutWorkflow(PageObjectManager pages) {
        this.pages = pages;
    }

    public CheckoutStepOnePage startCheckoutForProduct(String productName) {
        pages.inventoryPage().waitUntilLoaded();
        pages.inventoryPage().addProductToCart(productName);
        pages.inventoryPage().openCart();
        pages.cartPage().waitUntilLoaded();
        pages.cartPage().clickCheckout();
        return pages.checkoutStepOnePage().waitUntilLoaded();
    }

    public CheckoutStepTwoPage submitCustomerInformationExpectingSuccess(String firstName, String lastName, String postalCode) {
        return pages.checkoutStepOnePage().submitCheckoutInformationExpectingSuccess(firstName, lastName, postalCode);
    }

    public CheckoutCompletePage finishCheckout() {
        pages.checkoutStepTwoPage().clickFinish();
        return pages.checkoutCompletePage().waitUntilLoaded();
    }
}

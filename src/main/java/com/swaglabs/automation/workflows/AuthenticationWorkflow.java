package com.swaglabs.automation.workflows;

import com.swaglabs.automation.context.PageObjectManager;
import com.swaglabs.automation.pages.InventoryPage;
import com.swaglabs.automation.pages.LoginPage;

public class AuthenticationWorkflow {

    private final PageObjectManager pages;

    public AuthenticationWorkflow(PageObjectManager pages) {
        this.pages = pages;
    }

    public InventoryPage loginExpectingSuccess(String username, String password) {
        pages.loginPage().loginAs(username, password);
        return pages.inventoryPage().waitUntilLoaded();
    }

    public LoginPage logout() {
        pages.inventoryPage().logout();
        return pages.loginPage().waitUntilLoaded();
    }
}

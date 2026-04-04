package com.swaglabs.automation.context;

import com.swaglabs.automation.exceptions.FrameworkException;
import org.openqa.selenium.WebDriver;

public class TestContext {

    private WebDriver driver;
    private PageObjectManager pageObjectManager;

    public void setDriver(WebDriver driver) {
        this.driver = driver;
        this.pageObjectManager = new PageObjectManager(driver);
    }

    public WebDriver getDriver() {
        if (driver == null) {
            throw new FrameworkException("Driver has not been initialised for the current scenario.");
        }
        return driver;
    }

    public PageObjectManager pages() {
        if (pageObjectManager == null) {
            throw new FrameworkException("PageObjectManager has not been initialised for the current scenario.");
        }
        return pageObjectManager;
    }

    public void clear() {
        driver = null;
        pageObjectManager = null;
    }
}

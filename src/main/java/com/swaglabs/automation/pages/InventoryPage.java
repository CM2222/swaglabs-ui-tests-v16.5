package com.swaglabs.automation.pages;

import com.swaglabs.automation.components.HeaderComponent;
import com.swaglabs.automation.utils.WaitUtils;
import com.swaglabs.automation.utils.XPathUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryPage extends BasePage {

    private static final By INVENTORY_TITLE = By.className("title");
    private static final By INVENTORY_ITEMS = By.cssSelector(".inventory_item");
    private static final By PRODUCT_PRICES = By.cssSelector(".inventory_item_price");
    private static final By SORT_DROPDOWN = By.className("product_sort_container");
    private static final By CART_LINK = By.className("shopping_cart_link");

    private final HeaderComponent header;

    public InventoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    public InventoryPage waitUntilLoaded() {
        waitUntilPageReady(INVENTORY_TITLE, "inventory.html");
        waitUntilVisible(SORT_DROPDOWN);
        waitUntilVisible(CART_LINK);
        WaitUtils.untilAllVisible(driver, INVENTORY_ITEMS);
        return this;
    }

    public boolean isPageDisplayed() {
        waitUntilLoaded();
        return isDisplayed(INVENTORY_TITLE) && "Products".equals(textOf(INVENTORY_TITLE));
    }

    public void addProductToCart(String productName) {
        waitUntilLoaded();
        clickProductActionButton(productName);
    }

    public void removeProductFromCart(String productName) {
        waitUntilLoaded();
        clickProductActionButton(productName);
    }

    public void addProductsToCart(List<String> productNames) {
        int index;
        waitUntilLoaded();
        for (index = 0; index < productNames.size(); index++) {
            clickProductActionButton(productNames.get(index));
        }
    }

    public void openCart() {
        waitUntilLoaded();
        header.openCart();
    }

    public int getCartBadgeCount() {
        waitUntilLoaded();
        return header.getCartBadgeCount();
    }

    public void logout() {
        waitUntilLoaded();
        header.logout();
    }

    public void sortProductsByVisibleText(String visibleText) {
        waitUntilLoaded();
        Select select = new Select(waitUntilVisible(SORT_DROPDOWN));
        select.selectByVisibleText(visibleText);
        WaitUtils.untilSelectedOptionText(driver, SORT_DROPDOWN, visibleText);
        WaitUtils.waitUntilTextListStabilizes(driver, PRODUCT_PRICES);
    }

    public boolean arePricesSortedAscending() {
        List<BigDecimal> actualPrices = getDisplayedPrices();
        List<BigDecimal> sortedPrices = new ArrayList<BigDecimal>(actualPrices);
        Collections.sort(sortedPrices);
        return actualPrices.equals(sortedPrices);
    }

    public String getProductActionButtonText(String productName) {
        waitUntilLoaded();
        return waitUntilVisible(productActionButtonLocator(productName)).getText().trim();
    }

    private List<BigDecimal> getDisplayedPrices() {
        List<WebElement> priceElements = WaitUtils.untilAllVisible(driver, PRODUCT_PRICES);
        List<BigDecimal> prices = new ArrayList<BigDecimal>();
        int index;
        for (index = 0; index < priceElements.size(); index++) {
            String priceText = priceElements.get(index).getText();
            String normalizedText = priceText.replace("$", "").trim();
            prices.add(new BigDecimal(normalizedText));
        }

        return prices;
    }

    private void clickProductActionButton(String productName) {
        click(productActionButtonLocator(productName));
    }

    private By productActionButtonLocator(String productName) {
        String literal = XPathUtils.toXPathLiteral(productName.trim());
        return By.xpath("//div[@class='inventory_item'][.//div[contains(@class,'inventory_item_name')][normalize-space()=" + literal
                + "]]//button");
    }
}

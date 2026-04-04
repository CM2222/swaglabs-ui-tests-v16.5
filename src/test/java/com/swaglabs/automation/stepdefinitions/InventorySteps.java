package com.swaglabs.automation.stepdefinitions;

import com.swaglabs.automation.context.TestContext;
import com.swaglabs.automation.workflows.AuthenticationWorkflow;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

public class InventorySteps {

    private final TestContext testContext;

    public InventorySteps(TestContext testContext) {
        this.testContext = testContext;
    }

    @When("the user adds the following products to the cart:")
    public void theUserAddsTheFollowingProductsToTheCart(DataTable dataTable) {
        List<String> productNames = dataTable.asList(String.class);
        testContext.pages().inventoryPage().addProductsToCart(productNames);
    }

    @When("the user adds {string} from the inventory page")
    public void theUserAddsFromTheInventoryPage(String productName) {
        testContext.pages().inventoryPage().addProductToCart(productName);
    }

    @When("the user removes {string} from the inventory page")
    public void theUserRemovesFromTheInventoryPage(String productName) {
        testContext.pages().inventoryPage().removeProductFromCart(productName);
    }

    @Then("the cart badge should show {int} items")
    public void theCartBadgeShouldShowItems(int expectedCount) {
        int actualCount = testContext.pages().inventoryPage().getCartBadgeCount();
        Assert.assertEquals(actualCount, expectedCount, "Cart badge count mismatch.");
    }

    @Then("the product action button for {string} should display {string}")
    public void theProductActionButtonForShouldDisplay(String productName, String expectedLabel) {
        String actualButtonLabel = testContext.pages().inventoryPage().getProductActionButtonText(productName);
        Assert.assertEquals(actualButtonLabel, expectedLabel, "Unexpected product action button label.");
    }

    @When("the user opens the cart page")
    public void theUserOpensTheCartPage() {
        testContext.pages().inventoryPage().openCart();
    }

    @Then("the cart page should show {int} items")
    public void theCartPageShouldShowItems(int expectedCount) {
        Assert.assertTrue(
                testContext.pages().cartPage().isPageDisplayed(),
                "Expected the cart page to be displayed."
        );
        Assert.assertEquals(
                testContext.pages().cartPage().getCartItemCount(),
                expectedCount,
                "Cart item count mismatch."
        );
    }

    @When("the user sorts the products by {string}")
    public void theUserSortsTheProductsBy(String sortOption) {
        testContext.pages().inventoryPage().sortProductsByVisibleText(sortOption);
    }

    @Then("the inventory prices should be sorted in ascending order")
    public void theInventoryPricesShouldBeSortedInAscendingOrder() {
        Assert.assertTrue(
                testContext.pages().inventoryPage().arePricesSortedAscending(),
                "Expected product prices to be sorted in ascending order."
        );
    }

    @When("the user logs out from the application")
    public void theUserLogsOutFromTheApplication() {
        new AuthenticationWorkflow(testContext.pages()).logout();
    }
}

package com.swaglabs.automation.stepdefinitions;

import com.swaglabs.automation.context.TestContext;
import com.swaglabs.automation.workflows.CheckoutWorkflow;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.Map;

public class CheckoutSteps {

    private final TestContext testContext;

    public CheckoutSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    @When("the user adds {string} to the cart and starts checkout")
    public void theUserAddsToTheCartAndStartsCheckout(String productName) {
        new CheckoutWorkflow(testContext.pages()).startCheckoutForProduct(productName);
        Assert.assertTrue(
                testContext.pages().checkoutStepOnePage().isPageDisplayed(),
                "Expected checkout information page to be displayed."
        );
    }

    @When("the user submits checkout information:")
    public void theUserSubmitsCheckoutInformation(DataTable dataTable) {
        Map<String, String> checkoutData = dataTable.asMap(String.class, String.class);
        String firstName = getSafeTableValue(checkoutData, "firstName");
        String lastName = getSafeTableValue(checkoutData, "lastName");
        String postalCode = getSafeTableValue(checkoutData, "postalCode");

        if (allRequiredCheckoutFieldsPresent(firstName, lastName, postalCode)) {
            new CheckoutWorkflow(testContext.pages())
                    .submitCustomerInformationExpectingSuccess(firstName, lastName, postalCode);
            return;
        }

        testContext.pages().checkoutStepOnePage()
                .submitCheckoutInformationExpectingValidationError(firstName, lastName, postalCode);
    }

    @Then("the checkout overview page should be displayed")
    public void theCheckoutOverviewPageShouldBeDisplayed() {
        Assert.assertTrue(
                testContext.pages().checkoutStepTwoPage().isPageDisplayed(),
                "Expected the checkout overview page to be visible."
        );
    }

    @When("the user finishes the checkout")
    public void theUserFinishesTheCheckout() {
        new CheckoutWorkflow(testContext.pages()).finishCheckout();
    }

    @Then("the order completion message should contain {string}")
    public void theOrderCompletionMessageShouldContain(String expectedText) {
        Assert.assertTrue(
                testContext.pages().checkoutCompletePage().isPageDisplayed(),
                "Expected the checkout completion page to be displayed."
        );

        String actualHeader = testContext.pages().checkoutCompletePage().getCompletionHeader();
        Assert.assertTrue(
                actualHeader.contains(expectedText),
                "Expected checkout completion header to contain '" + expectedText + "' but was '" + actualHeader + "'."
        );
    }

    @Then("a checkout error containing {string} should be displayed")
    public void aCheckoutErrorContainingShouldBeDisplayed(String expectedText) {
        String actualMessage = testContext.pages().checkoutStepOnePage().getErrorMessage();
        Assert.assertTrue(
                actualMessage.contains(expectedText),
                "Expected checkout error to contain '" + expectedText + "' but was '" + actualMessage + "'."
        );
    }

    private boolean allRequiredCheckoutFieldsPresent(String firstName, String lastName, String postalCode) {
        return !firstName.trim().isEmpty() && !lastName.trim().isEmpty() && !postalCode.trim().isEmpty();
    }

    private String getSafeTableValue(Map<String, String> data, String key) {
        if (!data.containsKey(key)) {
            return "";
        }

        String value = data.get(key);
        if (value == null) {
            return "";
        }

        return value;
    }
}

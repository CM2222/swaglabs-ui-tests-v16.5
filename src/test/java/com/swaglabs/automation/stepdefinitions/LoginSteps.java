package com.swaglabs.automation.stepdefinitions;

import com.swaglabs.automation.context.TestContext;
import com.swaglabs.automation.workflows.AuthenticationWorkflow;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginSteps {

    private final TestContext testContext;

    public LoginSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    @Given("the user is on the Sauce Demo login page")
    public void theUserIsOnTheSauceDemoLoginPage() {
        Assert.assertTrue(
                testContext.pages().loginPage().isPageDisplayed(),
                "Expected the Sauce Demo login page to be visible."
        );
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWithUsernameAndPassword(String username, String password) {
        testContext.pages().loginPage().loginAs(username, password);
    }

    @Then("the inventory page should be displayed")
    public void theInventoryPageShouldBeDisplayed() {
        Assert.assertTrue(
                testContext.pages().inventoryPage().isPageDisplayed(),
                "Expected the inventory page to be visible after login."
        );
    }

    @Then("a login error containing {string} should be displayed")
    public void aLoginErrorContainingShouldBeDisplayed(String expectedText) {
        String actualMessage = testContext.pages().loginPage().getErrorMessage();
        Assert.assertTrue(
                actualMessage.contains(expectedText),
                "Expected login error to contain '" + expectedText + "' but was '" + actualMessage + "'."
        );
    }

    @Given("the user is logged in as {string} with password {string}")
    public void theUserIsLoggedInAsWithPassword(String username, String password) {
        theUserIsOnTheSauceDemoLoginPage();
        new AuthenticationWorkflow(testContext.pages()).loginExpectingSuccess(username, password);
        theInventoryPageShouldBeDisplayed();
    }

    @Then("the user should return to the login page")
    public void theUserShouldReturnToTheLoginPage() {
        Assert.assertTrue(
                testContext.pages().loginPage().waitUntilDisplayedAfterLogout(),
                "Expected the user to be back on the login page."
        );
    }
}

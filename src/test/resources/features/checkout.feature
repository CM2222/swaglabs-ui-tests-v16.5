@checkout
Feature: Checkout flow
  As a shopper
  I want to complete checkout correctly
  So that I can buy items and see validation when data is missing

  Background:
    Given the user is logged in as "standard_user" with password "secret_sauce"

  @smoke @regression
  Scenario: User can complete checkout for one product
    When the user adds "Sauce Labs Backpack" to the cart and starts checkout
    And the user submits checkout information:
      | firstName  | Test   |
      | lastName   | User   |
      | postalCode | 560001 |
    Then the checkout overview page should be displayed
    When the user finishes the checkout
    Then the order completion message should contain "Thank you"

  @regression @negative
  Scenario: Missing checkout details shows validation error
    When the user adds "Sauce Labs Backpack" to the cart and starts checkout
    And the user submits checkout information:
      | firstName  |        |
      | lastName   | User   |
      | postalCode | 560001 |
    Then a checkout error containing "First Name is required" should be displayed

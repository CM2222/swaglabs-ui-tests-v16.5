@inventory
Feature: Work with products on the inventory page
  As a logged in user
  I want to manage products and the cart
  So that I can complete shopping actions successfully

  Background:
    Given the user is logged in as "standard_user" with password "secret_sauce"

  @smoke @cart
  Scenario: Cart badge updates when multiple items are added
    When the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    Then the cart badge should show 2 items
    When the user opens the cart page
    Then the cart page should show 2 items

  @regression @cart
  Scenario: Product button changes from Add to cart to Remove
    When the user adds "Sauce Labs Backpack" from the inventory page
    Then the cart badge should show 1 items
    And the product action button for "Sauce Labs Backpack" should display "Remove"

  @regression @cart
  Scenario: User can remove a product from the inventory page
    When the user adds "Sauce Labs Backpack" from the inventory page
    Then the cart badge should show 1 items
    When the user removes "Sauce Labs Backpack" from the inventory page
    Then the cart badge should show 0 items
    And the product action button for "Sauce Labs Backpack" should display "Add to cart"

  @regression @sorting
  Scenario: Products can be sorted by price low to high
    When the user sorts the products by "Price (low to high)"
    Then the inventory prices should be sorted in ascending order

  @regression @logout
  Scenario: Logged in user can log out from the application
    When the user logs out from the application
    Then the user should return to the login page

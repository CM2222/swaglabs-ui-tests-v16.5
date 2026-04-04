@login
Feature: Login into SauceDemo
  As a valid or invalid user
  I want to attempt login
  So that I can access the application or see the right validation message

  @smoke @regression
  Scenario: Standard user can log in successfully
    Given the user is on the Sauce Demo login page
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the inventory page should be displayed

  @regression @negative
  Scenario: Locked out user sees a helpful error message
    Given the user is on the Sauce Demo login page
    When the user logs in with username "locked_out_user" and password "secret_sauce"
    Then a login error containing "locked out" should be displayed

  @regression @negative
  Scenario: Blank username is rejected
    Given the user is on the Sauce Demo login page
    When the user logs in with username "" and password "secret_sauce"
    Then a login error containing "Username is required" should be displayed

  @regression @negative
  Scenario Outline: Invalid credentials are rejected
    Given the user is on the Sauce Demo login page
    When the user logs in with username "<username>" and password "<password>"
    Then a login error containing "Username and password do not match" should be displayed

    Examples:
      | username      | password       |
      | standard_user | wrong_password |
      | unknown_user  | secret_sauce   |

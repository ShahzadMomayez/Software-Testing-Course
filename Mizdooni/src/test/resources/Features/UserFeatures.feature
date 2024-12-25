Feature: Add a new reservation to a user

  Scenario: Successfully add a new reservation
    Given a user with username "Shahzad" and email "shahzad.1382@gmail.com"
    And a restaurant named "Mac Donald"
    And the user wants to reserve a table for a time one hour from now
    When the user adds the reservation
    Then the user should have exactly 1 reservation
    And the reservation should match the created reservation


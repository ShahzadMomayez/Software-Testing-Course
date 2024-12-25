Feature: Restaurant review functionality

  Scenario: Add a review and verify the star count
    Given a restaurant "EOX-t" with a manager "Hatef"
    And the restaurant has a customer "Shahzad" who adds a review
    When the review is added with a rating of 4.7 for food, 2.0 for service, 1.0 for ambiance, and 3.0 for overall
    Then the restaurant's star count should be 3




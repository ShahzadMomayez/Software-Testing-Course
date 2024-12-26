Feature: Restaurant review functionality

  Scenario: Add a review and verify the star count
    Given a restaurant "EOX-t" with a manager "Hatef"
    And the restaurant has a customer "Shahzad" who adds a review
    When the review is added with a rating of 4.7 for food, 2.0 for service, 1.0 for ambiance, and 3.0 for overall
    Then the restaurant's star count should be 3


  Scenario: Replace an existing user's review
    Given a restaurant "Orkide" managed by user "Shahzad"
    And the restaurant has the following reviews with username "Sahar":
      | Food | Service | Ambiance | Overall | Comment              |
      | 3.0  | 3.5     | 3.0      | 3.0     | Needs improvement.   |
    When I replace the review by "Sahar" with:
      | Food | Service | Ambiance | Overall | Comment          |
      | 4.5  | 4.5     | 4.5      | 4.5     | Much improved!   |
    Then the restaurant should have 1 review
    And the reviews should include:
      | User  | Food | Service | Ambiance | Overall | Comment          |
      | Sahar | 4.5  | 4.5     | 4.5      | 4.5     | Much improved!   |



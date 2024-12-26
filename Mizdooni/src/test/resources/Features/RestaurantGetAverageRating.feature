Feature: Restaurant average rating functionality

  Scenario: Calculate the average rating of a restaurant
      Given a restaurant "EOX-t" with a manager "Hatef" for average rating
      And the restaurant has reviews for average rating:
        | user    | food | service | ambiance | overall | comment                      |
        | Shahzad | 4.7  | 2.0     | 1.0      | 3.0     | "Service was not ok"         |
        | Ali     | 3.5  | 4.0     | 2.5      | 3.5     | "Nice ambiance but average food" |
        | Sara    | 5.0  | 5.0     | 5.0      | 5.0     | "Excellent in all aspects"   |
      When the average rating is calculated
      Then the average food rating should be 4.4
      And the average service rating should be 3.7
      And the average ambiance rating should be 2.8
      And the average overall rating should be 3.8

  Scenario: Calculate the average rating when only 1 review is present
      Given a restaurant "The Cozy Corner" managed by user "Jane Doe" for average rating
      And the following reviews exist:
        | User       | Food | Service | Ambiance | Overall |
        | Alice      | 4.0  | 3.5     | 4.0      | 4.0     |
      When I calculate the average rating of the restaurant
      Then the average ratings should be:
        | Food   | Service | Ambiance | Overall |
        | 4.0    | 3.5     | 4.0     | 4.0    |

  Scenario: Calculate the average rating when no reviews are present
      Given a restaurant "KFC" managed by user "Mr.Smith" for average rating
      When I calculate the average rating of the restaurant
      Then the average ratings should be:
        | Food   | Service | Ambiance | Overall |
        | 0.0    | 0.0     | 0.0      | 0.0     |

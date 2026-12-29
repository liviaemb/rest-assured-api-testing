@regression
Feature: Retrieve a post by ID

  @smoke
  Scenario Outline: Return the requested post and its author
    When I request post <id>
    Then the response status is 200
    And the response matches the post schema
    And the post ID is <id> and its author ID is <author>

    Examples:
      | id | author |
      |  1 |      1 |
      | 11 |      2 |

  @negative
  Scenario: A missing post has no content fields
    When I request post 999999
    Then the response status is 404
    And the response is an empty JSON object

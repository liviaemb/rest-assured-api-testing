@regression
Feature: Retrieve a post by ID

  @smoke @data-driven
  Scenario Outline: Return post <id> for author <author>
    When I request post <id>
    Then the response status is 200
    And the response matches the post schema
    And the post ID is <id> and its author ID is <author>

    Examples:
      | id  | author |
      |   1 |      1 |
      |  11 |      2 |
      | 100 |     10 |

  @negative @data-driven
  Scenario Outline: Post ID <id> returns no resource
    When I request post <id>
    Then the response status is 404
    And the response is an empty JSON object

    Examples:
      | id     |
      | 0      |
      | -1     |
      | abc    |
      | 101    |
      | 999999 |

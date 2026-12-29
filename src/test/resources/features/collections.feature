@regression @collections @data-driven
Feature: Filter posts and follow their comments

  Scenario Outline: Author <author> has posts <first> through <last>
    When I filter posts by author "<author>"
    Then the response status is 200
    And every post belongs to author <author> with IDs <first> through <last>

    Examples:
      | author | first | last |
      | 1      | 1     | 10   |
      | 2      | 11    | 20   |
      | 10     | 91    | 100  |

  @negative
  Scenario Outline: Unmatched author filter <value> returns an empty list
    When I filter posts by author "<value>"
    Then the response status is 200
    And the response is an empty JSON array

    Examples:
      | value |
      | 0     |
      | abc   |

  @relationships
  Scenario Outline: Both comment routes return the same comments for post <id>
    Given I have retrieved post <id>
    When I retrieve its nested comments
    Then the response status is 200
    And both routes return comments <first> through <last> for that post

    Examples:
      | id | first | last |
      | 1  | 1     | 5    |
      | 11 | 51    | 55   |

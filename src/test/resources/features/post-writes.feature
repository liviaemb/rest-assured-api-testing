@regression @writes
Feature: Simulated post writes
  JSONPlaceholder returns a representation without persisting the change.

  Scenario: Create a post with a server-assigned ID
    When I create a post for author 2 with title "Weekend" and body "Book a train"
    Then the response status is 201
    And the response matches the post schema
    And the post ID is 101 and its author ID is 2
    And the title is "Weekend" and the body is "Book a train"

  Scenario: Replace an existing post
    When I replace post 1 for author 2 with title "New itinerary" and body "Take the bus"
    Then the response status is 200
    And the response matches the post schema
    And the post ID is 1 and its author ID is 2
    And the title is "New itinerary" and the body is "Take the bus"

  Scenario: Update only the title of an existing post
    Given I have retrieved post 11
    When I change only its title to "Morning walk"
    Then the response status is 200
    And the response matches the post schema
    And the new title is "Morning walk" with the original ID, author and body

  Scenario: Delete an existing post
    When I delete post 1
    Then the response status is 200
    And the response is an empty JSON object

Feature: Delete booking

  Scenario: Delete an existing booking and verify it is removed
    Given the booking API is available
    When I create a default booking
    Then the response status should be 200
    When I delete current booking
    Then the response status should be 201
    When I fetch current booking directly
    Then the response body should be "Not Found"

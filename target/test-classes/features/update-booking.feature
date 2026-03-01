Feature: Update booking

  Scenario: Fully update an existing booking
    Given the booking API is available
    When I create a default booking
    Then the response status should be 200
    When I update current booking with full payload
    Then the response status should be 200
    Then the updated booking response should contain full updated details

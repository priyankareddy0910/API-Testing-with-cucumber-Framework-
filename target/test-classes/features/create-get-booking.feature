Feature: Create and get booking

  Scenario: Create booking and fetch by id
    Given the booking API is available
    When I create a default booking
    Then the response status should be 200
    Then the create booking response should contain default booking details
    When I get booking by current booking id
    Then the response status should be 200
    Then the booking response should contain default booking details

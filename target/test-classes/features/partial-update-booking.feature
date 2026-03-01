Feature: Partial update booking

  Scenario: Partially update an existing booking
    Given the booking API is available
    When I create a default booking
    Then the response status should be 200
    When I partially update current booking
    Then the response status should be 200
    Then the partially updated booking response should contain expected details

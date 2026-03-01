Feature: Get booking ids

  Scenario: Get booking ids by name filter
    Given the booking API is available
    When I get booking ids filtered by firstname "Jim" and lastname "Brown"
    Then the response status should be 200
    Then the booking ids response should contain at least one id

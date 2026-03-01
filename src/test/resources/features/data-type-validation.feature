Feature: Data type validation

  Scenario: Validate response field data types
    Given the booking API is available
    When I create booking with schema validation payload
    Then the response status should be 200
    Then the response should have expected booking data types

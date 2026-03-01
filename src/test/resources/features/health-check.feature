Feature: Health check API

  Scenario: Verify ping endpoint is healthy
    Given the booking API is available
    When I call health check endpoint
    Then the response status should be 201

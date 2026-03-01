Feature: JSON schema validation

  Scenario: Validate create booking response against schema
    Given the booking API is available
    When I create booking with schema validation payload
    Then the response status should be 200
    Then booking firstname in response should be "Nadiia"
    Then the create booking response should match schema "schema.json"

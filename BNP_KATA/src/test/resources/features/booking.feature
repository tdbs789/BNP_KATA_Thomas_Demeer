Feature: Booking API

  # Health Check
  Scenario: Check API health
    When I send a GET request to the health endpoint
    Then the response status should be 201

  # Login
  Scenario: Login with valid credentials
    When I send a POST request to login with username "admin" and password "password123"
    Then the response status should be 200
    And I store the auth token

  # Create, Read, Delete Booking
  Scenario: Create, read and delete a booking
    When I create a new booking with firstname "John" lastname "Doe"
    Then the response status should be 200
    And I store the booking id
    When I read the created booking
    Then the response status should be 200
    When I delete the created booking
    Then the response status should be 201

  # Unauthorized Operations
  Scenario: Attempt to update booking without auth
    When I attempt to update booking id 1 without authorization
    Then the response status should be 403

  Scenario: Attempt to delete booking without auth
    When I attempt to delete booking id 1 without authorization
    Then the response status should be 403

  # Existing Booking Scenarios
  Scenario: Get booking by valid id
    When I pick a valid booking id
    And I send a GET request to booking id {int}
    Then the response status should be 200

  Scenario: Get booking with invalid id
    When I send a GET request to booking id 99999
    Then the response status should be 404

  Scenario: Get booking with negative id
    When I send a GET request to booking id -1
    Then the response status should be 404
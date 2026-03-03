package steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class BookingSteps {

    private Response response;
    private int createdBookingId;
    private String token;

    // -------------------- Health Check --------------------
    @When("I check the health of the API")
    public void healthCheck() {
        response = RestAssured.get("https://automationintesting.online/health");
    }

    @Then("the health status should be {int}")
    public void verifyHealthStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
    }

    // -------------------- Login --------------------
    @When("I login with username {string} and password {string}")
    public void login(String username, String password) {
        Map<String, Object> credentials = new HashMap<>();
        credentials.put("admin", username);
        credentials.put("password", password);

        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(credentials)
                .post("https://automationintesting.online/auth");

        token = response.jsonPath().getString("token");
    }

    @Then("the login should succeed with status {int}")
    public void verifyLoginStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
    }

    // -------------------- Get Booking --------------------
    @When("I send a GET request to booking id {int}")
    public void getBooking(int id) {
        response = RestAssured.get("https://automationintesting.online/booking/" + id);
    }

    @Then("the response status should be {int}")
    public void verifyStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
    }

    // -------------------- Create Booking --------------------
    @When("I create a new booking with firstname {string} lastname {string}")
    public void createBooking(String firstname, String lastname) {
        Map<String, Object> bookingDates = new HashMap<>();
        bookingDates.put("checkin", "2026-01-01");
        bookingDates.put("checkout", "2026-01-05");

        Map<String, Object> booking = new HashMap<>();
        booking.put("firstname", firstname);
        booking.put("lastname", lastname);
        booking.put("totalprice", 100);
        booking.put("depositpaid", true);
        booking.put("bookingdates", bookingDates);
        booking.put("additionalneeds", "Breakfast");

        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(booking)
                .post("https://automationintesting.online/booking");

        createdBookingId = response.jsonPath().getInt("bookingid");
    }

    // -------------------- Delete Booking --------------------
    @When("I delete the created booking")
    public void deleteBooking() {
        response = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .delete("https://automationintesting.online/booking/" + createdBookingId);
    }

    // -------------------- Unauthorized Access --------------------
    @When("I try to delete a booking without authorization for id {int}")
    public void deleteWithoutAuth(int id) {
        response = RestAssured.delete("https://automationintesting.online/booking/" + id);
    }

    @When("I try to create a booking without authorization")
    public void createWithoutAuth() {
        Map<String, Object> bookingDates = new HashMap<>();
        bookingDates.put("checkin", "2026-01-01");
        bookingDates.put("checkout", "2026-01-05");

        Map<String, Object> booking = new HashMap<>();
        booking.put("firstname", "Test");
        booking.put("lastname", "User");
        booking.put("totalprice", 100);
        booking.put("depositpaid", true);
        booking.put("bookingdates", bookingDates);
        booking.put("additionalneeds", "Breakfast");

        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(booking)
                .post("https://automationintesting.online/booking");
    }
}
package com.herokuapp.restfulbooker.steps;

import com.herokuapp.restfulbooker.model.Booking;
import com.herokuapp.restfulbooker.model.Bookingdates;
import com.herokuapp.restfulbooker.support.ApiHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.json.JSONObject;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ApiSteps {

    @Given("the booking API is available")
    public void theBookingApiIsAvailable() {
        assertTrue("Request spec should be initialized", ApiHooks.CONTEXT.spec != null);
    }

    @When("I call health check endpoint")
    public void iCallHealthCheckEndpoint() {
        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec).get("/ping");
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        assertEquals("Unexpected status code", expectedStatus, ApiHooks.CONTEXT.response.getStatusCode());
    }

    @When("I create a default booking")
    public void iCreateADefaultBooking() {
        JSONObject body = new JSONObject();
        body.put("firstname", "Oleksandr");
        body.put("lastname", "Semenenko");
        body.put("totalprice", 150);
        body.put("depositpaid", false);

        JSONObject bookingdates = new JSONObject();
        bookingdates.put("checkin", "2024-07-01");
        bookingdates.put("checkout", "2024-07-15");
        body.put("bookingdates", bookingdates);
        body.put("additionalneeds", "Baby crib");

        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .contentType(ContentType.JSON)
                .body(body.toString())
                .post("/booking");

        ApiHooks.CONTEXT.bookingId = ApiHooks.CONTEXT.response.jsonPath().getInt("bookingid");
    }

    @Then("the create booking response should contain default booking details")
    public void theCreateBookingResponseShouldContainDefaultBookingDetails() {
        JsonPath json = ApiHooks.CONTEXT.response.jsonPath();
        assertEquals("Oleksandr", json.getString("booking.firstname"));
        assertEquals("Semenenko", json.getString("booking.lastname"));
        assertEquals(150, json.getInt("booking.totalprice"));
        assertFalse(json.getBoolean("booking.depositpaid"));
        assertEquals("2024-07-01", json.getString("booking.bookingdates.checkin"));
        assertEquals("2024-07-15", json.getString("booking.bookingdates.checkout"));
        assertEquals("Baby crib", json.getString("booking.additionalneeds"));
    }

    @When("I get booking by current booking id")
    public void iGetBookingByCurrentBookingId() {
        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .pathParam("bookingId", ApiHooks.CONTEXT.bookingId)
                .get("/booking/{bookingId}");
    }

    @Then("the booking response should contain default booking details")
    public void theBookingResponseShouldContainDefaultBookingDetails() {
        JsonPath json = ApiHooks.CONTEXT.response.jsonPath();
        assertEquals("Oleksandr", json.getString("firstname"));
        assertEquals("Semenenko", json.getString("lastname"));
        assertEquals(150, json.getInt("totalprice"));
        assertFalse(json.getBoolean("depositpaid"));
        assertEquals("2024-07-01", json.getString("bookingdates.checkin"));
        assertEquals("2024-07-15", json.getString("bookingdates.checkout"));
        assertEquals("Baby crib", json.getString("additionalneeds"));
    }

    @When("I get booking ids filtered by firstname {string} and lastname {string}")
    public void iGetBookingIdsFilteredByFirstnameAndLastname(String firstname, String lastname) {
        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .get("/booking");
    }

    @Then("the booking ids response should contain at least one id")
    public void theBookingIdsResponseShouldContainAtLeastOneId() {
        List<Integer> bookingIds = ApiHooks.CONTEXT.response.jsonPath().getList("bookingid");
        assertTrue("Expected at least one booking id", bookingIds != null && !bookingIds.isEmpty());
    }

    @When("I update current booking with full payload")
    public void iUpdateCurrentBookingWithFullPayload() {
        JSONObject body = new JSONObject();
        body.put("firstname", "Nadiia");
        body.put("lastname", "Semenenko");
        body.put("totalprice", 125);
        body.put("depositpaid", true);

        JSONObject bookingdates = new JSONObject();
        bookingdates.put("checkin", "2024-07-01");
        bookingdates.put("checkout", "2024-07-15");
        body.put("bookingdates", bookingdates);
        body.put("additionalneeds", "Baby crib");

        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .auth().preemptive().basic("admin", "password123")
                .contentType(ContentType.JSON)
                .body(body.toString())
                .put("/booking/" + ApiHooks.CONTEXT.bookingId);
    }

    @Then("the updated booking response should contain full updated details")
    public void theUpdatedBookingResponseShouldContainFullUpdatedDetails() {
        JsonPath json = ApiHooks.CONTEXT.response.jsonPath();
        assertEquals("Nadiia", json.getString("firstname"));
        assertEquals("Semenenko", json.getString("lastname"));
        assertEquals(125, json.getInt("totalprice"));
        assertTrue(json.getBoolean("depositpaid"));
        assertEquals("2024-07-01", json.getString("bookingdates.checkin"));
        assertEquals("2024-07-15", json.getString("bookingdates.checkout"));
        assertEquals("Baby crib", json.getString("additionalneeds"));
    }

    @When("I partially update current booking")
    public void iPartiallyUpdateCurrentBooking() {
        JSONObject body = new JSONObject();
        body.put("firstname", "Nadiia");

        JSONObject bookingdates = new JSONObject();
        bookingdates.put("checkin", "2024-08-01");
        bookingdates.put("checkout", "2024-08-15");
        body.put("bookingdates", bookingdates);

        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .auth().preemptive().basic("admin", "password123")
                .contentType(ContentType.JSON)
                .body(body.toString())
                .patch("/booking/" + ApiHooks.CONTEXT.bookingId);
    }

    @Then("the partially updated booking response should contain expected details")
    public void thePartiallyUpdatedBookingResponseShouldContainExpectedDetails() {
        JsonPath json = ApiHooks.CONTEXT.response.jsonPath();
        assertEquals("Nadiia", json.getString("firstname"));
        assertEquals("Semenenko", json.getString("lastname"));
        assertEquals(150, json.getInt("totalprice"));
        assertFalse(json.getBoolean("depositpaid"));
        assertEquals("2024-08-01", json.getString("bookingdates.checkin"));
        assertEquals("2024-08-15", json.getString("bookingdates.checkout"));
        assertEquals("Baby crib", json.getString("additionalneeds"));
    }

    @When("I delete current booking")
    public void iDeleteCurrentBooking() {
        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .auth().preemptive().basic("admin", "password123")
                .delete("/booking/" + ApiHooks.CONTEXT.bookingId);
    }

    @When("I fetch current booking directly")
    public void iFetchCurrentBookingDirectly() {
        ApiHooks.CONTEXT.response = RestAssured.get("https://restful-booker.herokuapp.com/booking/" + ApiHooks.CONTEXT.bookingId);
    }

    @Then("the response body should be {string}")
    public void theResponseBodyShouldBe(String expectedBody) {
        assertEquals(expectedBody, ApiHooks.CONTEXT.response.getBody().asString());
    }

    @When("I create booking with schema validation payload")
    public void iCreateBookingWithSchemaValidationPayload() {
        Bookingdates bookingdates = new Bookingdates("2024-07-01", "2024-07-15");
        Booking booking = new Booking("Nadiia", "Semenenko", 200, false, bookingdates, "Baby crib");

        ApiHooks.CONTEXT.response = RestAssured.given(ApiHooks.CONTEXT.spec)
                .contentType(ContentType.JSON)
                .body(booking)
                .post("/booking");

        ApiHooks.CONTEXT.bookingId = ApiHooks.CONTEXT.response.jsonPath().getInt("bookingid");
    }

    @Then("booking firstname in response should be {string}")
    public void bookingFirstnameInResponseShouldBe(String expectedFirstName) {
        ApiHooks.CONTEXT.response.then().body("booking.firstname", equalTo(expectedFirstName));
    }

    @Then("the create booking response should match schema {string}")
    public void theCreateBookingResponseShouldMatchSchema(String schemaFileName) {
        ApiHooks.CONTEXT.response.then().body(matchesJsonSchemaInClasspath(schemaFileName));
    }

    @Then("the response should have expected booking data types")
    public void theResponseShouldHaveExpectedBookingDataTypes() {
        JsonPath json = ApiHooks.CONTEXT.response.jsonPath();

        assertThat(json.get("bookingid"), instanceOf(Integer.class));
        assertThat(json.get("booking.firstname"), instanceOf(String.class));
        assertThat(json.get("booking.lastname"), instanceOf(String.class));
        assertThat(json.get("booking.totalprice"), instanceOf(Integer.class));
        assertThat(json.get("booking.depositpaid"), instanceOf(Boolean.class));
        assertThat(json.get("booking.bookingdates.checkin"), instanceOf(String.class));
        assertThat(json.get("booking.bookingdates.checkout"), instanceOf(String.class));
        assertThat(json.get("booking.additionalneeds"), instanceOf(String.class));
    }
}

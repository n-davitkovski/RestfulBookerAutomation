package org.example.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.junit.jupiter.api.Assertions.*;

public class BookingTests extends BaseTest{
    private static final String BOOKING_ENDPOINT = "/booking";

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "password123";

    private String getAuthToken() {

        String token = given()
                .spec(getRequestSpec())
                .body(Map.of(
                        "username", VALID_USERNAME,
                        "password", VALID_PASSWORD
                ))

                .when()
                .post("/auth")

                .then()
                .statusCode(200)
                .extract()
                .path("token");

        assertNotNull(token,
                "Authentication token should not be null.");

        assertFalse(token.isBlank(),
                "Authentication token should not be empty.");

        return token;
    }

    @Test
    @DisplayName("Verify complete booking lifecycle")
    public void completeBookingLifecycleTest() {

        // STEP 1: Create a booking (POST)

        Map<String, Object> bookingRequest = Map.of(
                "firstname", "John",
                "lastname", "Smith",
                "totalprice", 150,
                "depositpaid", true,
                "bookingdates", Map.of(
                        "checkin", "2027-01-10",
                        "checkout", "2027-01-15"
                ),
                "additionalneeds", "Breakfast"
        );

        Response createResponse = given()
                .spec(getRequestSpec())
                .body(bookingRequest)

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .statusCode(200)
                .extract()
                .response();

        int bookingId = createResponse.jsonPath().getInt("bookingid");

        assertTrue(bookingId > 0,
                "Booking ID should be greater than zero.");


        // STEP 2: Retrieve the booking (GET)

        Response getResponse = given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertEquals("John",
                getResponse.jsonPath().getString("firstname"));

        assertEquals("Smith",
                getResponse.jsonPath().getString("lastname"));


        // STEP 3: Fully update the booking (PUT)

        String token = getAuthToken();

        Map<String, Object> updatedBooking = Map.of(
                "firstname", "Michael",
                "lastname", "Johnson",
                "totalprice", 250,
                "depositpaid", false,
                "bookingdates", Map.of(
                        "checkin", "2027-01-20",
                        "checkout", "2027-01-25"
                ),
                "additionalneeds", "Lunch"
        );

        Response putResponse = given()
                .spec(getRequestSpec())
                .cookie("token", token)
                .body(updatedBooking)

                .when()
                .put(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertEquals("Michael",
                putResponse.jsonPath().getString("firstname"));

        assertEquals("Johnson",
                putResponse.jsonPath().getString("lastname"));

        assertEquals(250,
                putResponse.jsonPath().getInt("totalprice"));


        // STEP 4: Partially update the booking (PATCH)

        Map<String, Object> partialUpdate = Map.of(
                "firstname", "David",
                "totalprice", 300
        );

        Response patchResponse = given()
                .spec(getRequestSpec())
                .cookie("token", token)
                .body(partialUpdate)

                .when()
                .patch(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertEquals("David",
                patchResponse.jsonPath().getString("firstname"));

        assertEquals(300,
                patchResponse.jsonPath().getInt("totalprice"));

        assertEquals("Johnson",
                patchResponse.jsonPath().getString("lastname"),
                "Last name should remain unchanged.");


        // STEP 5: Delete the booking (DELETE)

        given()
                .spec(getRequestSpec())
                .cookie("token", token)

                .when()
                .delete(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(201);


        // STEP 6: Verify that the booking was deleted (GET)

        given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(404);
    }
}

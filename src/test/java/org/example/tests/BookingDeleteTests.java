package org.example.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BookingDeleteTests extends BaseTest{
    private static final String BOOKING_ENDPOINT = "/booking";

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "password123";

    private int createBooking() {

        Map<String, Object> bookingRequest = Map.of(
                "firstname", "John",
                "lastname", "Smith",
                "totalprice", 150,
                "depositpaid", true,
                "bookingdates", Map.of(
                        "checkin", "2026-12-20",
                        "checkout", "2026-12-25"
                ),
                "additionalneeds", "Breakfast"
        );

        return given()
                .spec(getRequestSpec())
                .body(bookingRequest)

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");
    }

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
    @DisplayName("Verify booking can be deleted with valid authentication")
    public void deleteBookingWithValidAuthenticationTest() {

        int bookingId = createBooking();
        String token = getAuthToken();

        given()
                .spec(getRequestSpec())
                .cookie("token", token)

                .when()
                .delete(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(201);

        given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Verify booking cannot be deleted without authentication")
    public void deleteBookingWithoutAuthenticationTest() {

        int bookingId = createBooking();

        given()
                .spec(getRequestSpec())

                .when()
                .delete(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(403);

        // Verify that the booking still exists
        given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Verify booking cannot be deleted with invalid authentication")
    public void deleteBookingWithInvalidAuthenticationTest() {

        int bookingId = createBooking();

        given()
                .spec(getRequestSpec())
                .cookie("token", "invalid_token")

                .when()
                .delete(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(403);

        // Verify that the booking still exists
        given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Verify deletion of non-existing booking")
    public void deleteNonExistingBookingTest() {

        String token = getAuthToken();

        given()
                .spec(getRequestSpec())
                .cookie("token", token)

                .when()
                .delete(BOOKING_ENDPOINT + "/999999999")

                .then()
                .statusCode(405);
    }
}

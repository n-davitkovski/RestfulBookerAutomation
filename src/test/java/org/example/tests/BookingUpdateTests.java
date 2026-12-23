package org.example.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.junit.jupiter.api.Assertions.*;

public class BookingUpdateTests extends BaseTest{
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

        assertNotNull(token, "Authentication token should not be null.");
        assertFalse(token.isBlank(), "Authentication token should not be empty.");

        return token;
    }

    @Test
    @DisplayName("Verify booking can be fully updated using PUT")
    public void updateBookingWithPutTest() {

        int bookingId = createBooking();
        String token = getAuthToken();

        Map<String, Object> updatedBooking = Map.of(
                "firstname", "Michael",
                "lastname", "Johnson",
                "totalprice", 250,
                "depositpaid", false,
                "bookingdates", Map.of(
                        "checkin", "2026-12-26",
                        "checkout", "2026-12-30"
                ),
                "additionalneeds", "Lunch"
        );

        Response response = given()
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
                response.jsonPath().getString("firstname"));

        assertEquals("Johnson",
                response.jsonPath().getString("lastname"));

        assertEquals(250,
                response.jsonPath().getInt("totalprice"));

        assertFalse(response.jsonPath().getBoolean("depositpaid"));

        assertEquals("Lunch",
                response.jsonPath().getString("additionalneeds"));
    }

    @Test
    @DisplayName("Verify booking can be partially updated using PATCH")
    public void updateBookingWithPatchTest() {

        int bookingId = createBooking();
        String token = getAuthToken();

        Map<String, Object> updatedFields = Map.of(
                "firstname", "David",
                "totalprice", 300
        );

        Response response = given()
                .spec(getRequestSpec())
                .cookie("token", token)
                .body(updatedFields)

                .when()
                .patch(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertEquals("David",
                response.jsonPath().getString("firstname"));

        assertEquals(300,
                response.jsonPath().getInt("totalprice"));

        assertEquals("Smith",
                response.jsonPath().getString("lastname"),
                "Last name should remain unchanged.");

        assertTrue(response.jsonPath().getBoolean("depositpaid"),
                "Deposit paid should remain unchanged.");
    }

    @Test
    @DisplayName("Verify PUT request without authentication is rejected")
    public void updateBookingWithoutAuthenticationTest() {

        int bookingId = createBooking();

        Map<String, Object> updatedBooking = Map.of(
                "firstname", "Michael",
                "lastname", "Johnson",
                "totalprice", 250,
                "depositpaid", false,
                "bookingdates", Map.of(
                        "checkin", "2026-12-26",
                        "checkout", "2026-12-30"
                )
        );

        given()
                .spec(getRequestSpec())
                .body(updatedBooking)

                .when()
                .put(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(403);
    }

    @Test
    @DisplayName("Verify PATCH request without authentication is rejected")
    public void updateBookingWithPatchWithoutAuthenticationTest() {

        int bookingId = createBooking();

        given()
                .spec(getRequestSpec())
                .body(Map.of("firstname", "David"))

                .when()
                .patch(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(403);
    }
}

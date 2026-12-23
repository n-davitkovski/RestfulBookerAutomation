package org.example.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.junit.jupiter.api.Assertions.*;

public class BookingCreateTests extends BaseTest{
    private static final String BOOKING_ENDPOINT = "/booking";

    @Test
    @DisplayName("Verify booking can be created with valid data")
    public void createBookingWithValidDataTest() {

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

        Response response = given()
                .spec(getRequestSpec())
                .body(bookingRequest)

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertNotNull(response.jsonPath().get("bookingid"),
                "Booking ID should not be null.");

        assertEquals("John",
                response.jsonPath().getString("booking.firstname"),
                "First name should match.");

        assertEquals("Smith",
                response.jsonPath().getString("booking.lastname"),
                "Last name should match.");

        assertEquals(150,
                response.jsonPath().getInt("booking.totalprice"),
                "Total price should match.");

        assertTrue(response.jsonPath().getBoolean("booking.depositpaid"),
                "Deposit paid should be true.");

        assertEquals("Breakfast",
                response.jsonPath().getString("booking.additionalneeds"),
                "Additional needs should match.");
    }

    @Test
    @DisplayName("Verify booking can be created without additional needs")
    public void createBookingWithoutAdditionalNeedsTest() {

        Map<String, Object> bookingRequest = Map.of(
                "firstname", "John",
                "lastname", "Smith",
                "totalprice", 150,
                "depositpaid", true,
                "bookingdates", Map.of(
                        "checkin", "2026-12-20",
                        "checkout", "2026-12-25"
                )
        );

        given()
                .spec(getRequestSpec())
                .body(bookingRequest)

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Verify booking can be created with zero total price")
    public void createBookingWithZeroTotalPriceTest() {

        Map<String, Object> bookingRequest = Map.of(
                "firstname", "John",
                "lastname", "Smith",
                "totalprice", 0,
                "depositpaid", false,
                "bookingdates", Map.of(
                        "checkin", "2026-12-20",
                        "checkout", "2026-12-25"
                )
        );

        given()
                .spec(getRequestSpec())
                .body(bookingRequest)

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .statusCode(200);
    }
}

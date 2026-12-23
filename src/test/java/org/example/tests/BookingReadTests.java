package org.example.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BookingReadTests {
    private static final String BOOKING_ENDPOINT = "/booking";

    @Test
    @DisplayName("Verify all bookings can be retrieved")
    public void getAllBookingsTest() {

        Response response = given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertNotNull(response.jsonPath().getList("$"),
                "Booking list should not be null.");
    }

    @Test
    @DisplayName("Verify a booking can be retrieved by ID")
    public void getBookingByIdTest() {

        int bookingId = given()
                .spec(getRequestSpec())

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        Response response = given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/" + bookingId)

                .then()
                .statusCode(200)
                .extract()
                .response();

        assertNotNull(response.jsonPath().getString("firstname"),
                "Booking first name should not be null.");

        assertNotNull(response.jsonPath().getString("lastname"),
                "Booking last name should not be null.");
    }

    @Test
    @DisplayName("Verify booking retrieval with invalid ID")
    public void getBookingWithInvalidIdTest() {

        given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/999999999")

                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Verify booking retrieval with non-numeric ID")
    public void getBookingWithNonNumericIdTest() {

        given()
                .spec(getRequestSpec())

                .when()
                .get(BOOKING_ENDPOINT + "/invalid")

                .then()
                .statusCode(404);
    }
}

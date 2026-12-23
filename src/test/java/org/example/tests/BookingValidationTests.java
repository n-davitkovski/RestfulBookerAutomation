package org.example.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BookingValidationTests extends BaseTest{
    private static final String BOOKING_ENDPOINT = "/booking";

    private Map<String, Object> createValidBookingData() {

        Map<String, Object> booking = new HashMap<>();

        booking.put("firstname", "John");
        booking.put("lastname", "Smith");
        booking.put("totalprice", 150);
        booking.put("depositpaid", true);

        booking.put("bookingdates", Map.of(
                "checkin", "2027-01-10",
                "checkout", "2027-01-15"
        ));

        booking.put("additionalneeds", "Breakfast");

        return booking;
    }

    private int sendBookingRequest(Map<String, Object> bookingData) {

        return given()
                .spec(getRequestSpec())
                .body(bookingData)

                .when()
                .post(BOOKING_ENDPOINT)

                .then()
                .extract()
                .statusCode();
    }

    @Test
    @DisplayName("Verify booking creation with missing first name")
    public void createBookingWithMissingFirstNameTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.remove("firstname");

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject booking with missing first name.");
    }

    @Test
    @DisplayName("Verify booking creation with missing last name")
    public void createBookingWithMissingLastNameTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.remove("lastname");

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject booking with missing last name.");
    }

    @Test
    @DisplayName("Verify booking creation with missing booking dates")
    public void createBookingWithMissingBookingDatesTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.remove("bookingdates");

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject booking with missing booking dates.");
    }

    @Test
    @DisplayName("Verify booking creation with empty first name")
    public void createBookingWithEmptyFirstNameTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.put("firstname", "");

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject booking with empty first name.");
    }

    @Test
    @DisplayName("Verify booking creation with empty last name")
    public void createBookingWithEmptyLastNameTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.put("lastname", "");

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject booking with empty last name.");
    }

    @Test
    @DisplayName("Verify booking creation with invalid total price data type")
    public void createBookingWithInvalidTotalPriceTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.put("totalprice", 0.45);

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject invalid total price data type.");
    }

    @Test
    @DisplayName("Verify booking creation with negative total price")
    public void createBookingWithNegativeTotalPriceTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.put("totalprice", -150);

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject negative total price.");
    }

    @Test
    @DisplayName("Verify booking creation with invalid check-in date format")
    public void createBookingWithInvalidCheckInDateTest() {

        Map<String, Object> booking = createValidBookingData();

        booking.put("bookingdates", Map.of(
                "checkin", "10-01-2027",
                "checkout", "2027-01-15"
        ));

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject invalid check-in date format.");
    }

    @Test
    @DisplayName("Verify booking creation with checkout date before check-in")
    public void createBookingWithInvalidDateRangeTest() {

        Map<String, Object> booking = createValidBookingData();

        booking.put("bookingdates", Map.of(
                "checkin", "2027-01-15",
                "checkout", "2027-01-10"
        ));

        int statusCode = sendBookingRequest(booking);

        assertEquals(400, statusCode,
                "API should reject checkout date before check-in date.");
    }

    @Test
    @DisplayName("Verify booking creation with zero total price")
    public void createBookingWithZeroTotalPriceTest() {

        Map<String, Object> booking = createValidBookingData();
        booking.put("totalprice", 0);

        int statusCode = sendBookingRequest(booking);

        assertEquals(200, statusCode,
                "API should accept zero total price.");
    }
}

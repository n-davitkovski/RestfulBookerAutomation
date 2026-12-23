package org.example.tests;

import io.restassured.RestAssured;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AuthTests extends BaseTest{
    private static final String AUTH_ENDPOINT = "/auth";

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "password123";

    @Test
    @DisplayName("Verify authentication with valid credentials")
    public void successfulAuthenticationTest() {

        String token = given()
                .spec(getRequestSpec())
                .body(Map.of(
                        "username", VALID_USERNAME,
                        "password", VALID_PASSWORD
                ))

                .when()
                .post(AUTH_ENDPOINT)

                .then()
                .statusCode(200)
                .extract()
                .path("token");

        assertNotNull(token,
                "Authentication token should not be null.");

        assertFalse(token.isBlank(),
                "Authentication token should not be empty.");
    }

    @Test
    @DisplayName("Verify authentication with invalid username")
    public void authenticationWithInvalidUsernameTest() {

        verifyBadCredentials(Map.of(
                "username", "invalidUser",
                "password", VALID_PASSWORD
        ));
    }

    @Test
    @DisplayName("Verify authentication with invalid password")
    public void authenticationWithInvalidPasswordTest() {

        verifyBadCredentials(Map.of(
                "username", VALID_USERNAME,
                "password", "invalidPassword"
        ));
    }

    @Test
    @DisplayName("Verify authentication with invalid credentials")
    public void authenticationWithInvalidCredentialsTest() {

        verifyBadCredentials(Map.of(
                "username", "invalidUser",
                "password", "invalidPassword"
        ));
    }

    @Test
    @DisplayName("Verify authentication with empty username")
    public void authenticationWithEmptyUsernameTest() {

        verifyBadCredentials(Map.of(
                "username", "",
                "password", VALID_PASSWORD
        ));
    }

    @Test
    @DisplayName("Verify authentication with empty password")
    public void authenticationWithEmptyPasswordTest() {

        verifyBadCredentials(Map.of(
                "username", VALID_USERNAME,
                "password", ""
        ));
    }

    @Test
    @DisplayName("Verify authentication with missing credentials")
    public void authenticationWithMissingCredentialsTest() {

        verifyBadCredentials(Map.of());
    }

    // Reusable method for invalid authentication scenarios
    private void verifyBadCredentials(Map<String, String> requestBody) {

        given()
                .spec(getRequestSpec())
                .body(requestBody)

                .when()
                .post(AUTH_ENDPOINT)

                .then()
                .statusCode(200)
                .body("reason", equalTo("Bad credentials"));
    }
}

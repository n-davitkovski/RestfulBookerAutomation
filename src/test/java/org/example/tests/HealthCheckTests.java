package org.example.tests;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.example.specs.RequestSpecs.getRequestSpec;

public class HealthCheckTests extends BaseTest{
    @Test
    public void verifyHealthCheckTest() {

        given()
                .spec(getRequestSpec())

                .when()
                .get("/ping")

                .then()
                .statusCode(201);
    }
}

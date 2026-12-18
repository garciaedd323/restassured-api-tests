package com.garciaedd323.booker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class HealthTest {

    @Test
    @DisplayName("API health check responds 201")
    void apiHealthCheck(){
      given()
        .baseUri("https://restful-booker.herokuapp.com")
      .when().get("/ping")
      .then()
              // Restful-Booker returns 201 on /ping instead of the standard 200
              .statusCode(201);

    }
}

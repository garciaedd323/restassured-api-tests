package com.garciaedd323.booker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.*;

public class BookingTest {

    private static String token;

    private final List<Integer> createdIds = new ArrayList<>();

    @BeforeAll
    static void getToken() {
        token =
        given()
                .baseUri("https://restful-booker.herokuapp.com")
                .contentType("application/json")
                .body(UserData.USER_LOGIN)
                .when()
                .post("/auth")
                .then()
                .statusCode(200)
                .extract().path("token");

    }

    private int createTestBooking() {
        int id = given()
                .baseUri("https://restful-booker.herokuapp.com")
                .contentType("application/json")
                .body(BookingData.NEW_BOOKING)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .extract().path("bookingid");
        createdIds.add(id);
        return id;
    }

    @Test
    @DisplayName("updating a booking replaces its data")
    void updateBooking(){
         int id = createTestBooking();
               given()
                       .baseUri("https://restful-booker.herokuapp.com")
                       .cookie("token", token)
                       .contentType("application/json")
                       .body(BookingData.UPDATE_BOOKING)
                       .when()
                       .put("/booking/{id}", id)
                       .then()
                       .statusCode(200)
                       .body("", equalTo(BookingData.UPDATE_BOOKING));
    }


    @Test
    @DisplayName("creating a booking returns it with an id")
    void createBooking(){
        int bookingId =
                given()
                        .baseUri("https://restful-booker.herokuapp.com")
                        .contentType("application/json")
                        .body(BookingData.NEW_BOOKING)
                        .when()
                        .post("/booking")
                        .then()
                        .statusCode(200)
                        .body("booking.firstname", equalTo("Gael"))
                        .body("bookingid", greaterThan(0))
                        .body("booking", equalTo(BookingData.NEW_BOOKING))
                        .extract().path("bookingid");

        createdIds.add(bookingId);

    }

    @Test
    @DisplayName("delete booking by id after created")
    void deleteBooking(){
        int id = createTestBooking();
        given()
                .baseUri("https://restful-booker.herokuapp.com")
                .cookie("token", token)
                .when()
                .delete("/booking/{id}", id)
                .then()
                .statusCode(201);

        createdIds.remove(Integer.valueOf(id));

        given()
                .baseUri("https://restful-booker.herokuapp.com")
                .when()
                .get("/booking/{id}", id)
                .then()
                .statusCode(404);

    }

    @AfterEach
    void cleanUp(){
        for (int id: createdIds){
            given()
                    .baseUri("https://restful-booker.herokuapp.com")
                    .cookie("token", token)
                    .when()
                    .delete("/booking/{id}",id)
                    .then()
                    .statusCode(201);

        }

    }






}

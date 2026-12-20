package com.garciaedd323.booker;

import java.util.Map;

class BookingData {

    static final Map<String, Object> NEW_BOOKING = Map.of(
            "firstname", "Gael",
            "lastname","Garcia",
            "totalprice", 214,
            "depositpaid", true,
            "bookingdates", Map.of("checkin", "2008-03-15", "checkout", "2008-04-15"),
            "additionalneeds", "sauna"
    );

    static final Map<String, Object> UPDATE_BOOKING = Map.of(
            "firstname", "Gael",
            "lastname","Nunez",
            "totalprice", 300,
            "depositpaid", true,
            "bookingdates", Map.of("checkin", "2008-03-15", "checkout", "2008-04-15"),
            "additionalneeds", "sauna"
    );
}

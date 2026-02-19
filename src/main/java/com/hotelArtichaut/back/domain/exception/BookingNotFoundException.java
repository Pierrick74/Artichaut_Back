package com.hotelArtichaut.back.domain.exception;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(int id) {
        super("Booking not found: " + id);
    }
}
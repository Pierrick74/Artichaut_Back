package com.hotelArtichaut.back.domain.exception;

public class OptionBookingNotFoundException extends RuntimeException {

    public OptionBookingNotFoundException(int id) {
        super("OptionBooking not found: " + id);
    }
}
package com.hotelArtichaut.back.domain.exception;

public class BookingAlreadyExistsException extends RuntimeException {

    public BookingAlreadyExistsException(int roomId) {
        super("A booking already exists for room " + roomId + " on these dates");
    }
}
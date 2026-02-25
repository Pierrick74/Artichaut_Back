package com.hotelArtichaut.back.domain.exception;

public class RoomAlreadyExistsException  extends RuntimeException {

    public RoomAlreadyExistsException (int roomNumber) {
        super("A Room with the number " + roomNumber + " already exists.");
    }
}

package com.hotelArtichaut.back.domain.exception;

public class RoomTypeAlreadyExistsException extends RuntimeException {
    public RoomTypeAlreadyExistsException(String typeName) {
        super("A Room type with the name " + typeName + " already exists.");
    }
}

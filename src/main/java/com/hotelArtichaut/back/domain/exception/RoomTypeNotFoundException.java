package com.hotelArtichaut.back.domain.exception;

public class RoomTypeNotFoundException extends RuntimeException {

    public RoomTypeNotFoundException (int idType) {
        super("Room type not found: " + idType);
    }

    public RoomTypeNotFoundException (String typeName) {
        super("Room type not found: " + typeName);
    }
}

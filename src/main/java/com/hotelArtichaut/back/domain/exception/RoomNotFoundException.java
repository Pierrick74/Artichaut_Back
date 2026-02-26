package com.hotelArtichaut.back.domain.exception;

public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException (int idRoom) {
        super("Room not found: " + idRoom);
    }
}

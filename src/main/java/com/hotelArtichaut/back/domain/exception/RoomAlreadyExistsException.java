package com.hotelArtichaut.back.domain.exception;

public class RoomAlreadyExistsException  extends RuntimeException {

    public RoomAlreadyExistsException (int roomNumber) {
        super("chambre déjà présente pour ce numéro : " + roomNumber);
    }
}

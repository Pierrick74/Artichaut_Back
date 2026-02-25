package com.hotelArtichaut.back.domain.exception;

public class OptionRoomTypeNotFoundException extends RuntimeException {
    public OptionRoomTypeNotFoundException(int id) {
        super("OptionRoomType not found: " + id);
    }
}
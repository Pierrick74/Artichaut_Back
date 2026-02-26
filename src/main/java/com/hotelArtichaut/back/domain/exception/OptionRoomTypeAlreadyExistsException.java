package com.hotelArtichaut.back.domain.exception;

public class OptionRoomTypeAlreadyExistsException extends RuntimeException {
    public OptionRoomTypeAlreadyExistsException(int idType, int idOption) {
        super("OptionRoomType already exists for idType: " + idType + " and idOption: " + idOption);
    }
}
package com.hotelArtichaut.back.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ClientAlreadyExistsForUserException extends RuntimeException {
    public ClientAlreadyExistsForUserException(int userId) {
        super("A client already exists for user " + userId);
    }
}
package com.hotelArtichaut.back.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ClientNotFoundById extends RuntimeException {

    public ClientNotFoundById(int id) {
        super("Client not found " + id);
    }
}
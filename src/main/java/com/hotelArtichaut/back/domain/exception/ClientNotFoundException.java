package com.hotelArtichaut.back.domain.exception;

public class ClientNotFoundException extends RuntimeException {
    public ClientNotFoundException(int id)
    {
        super("Client not found " + id);
    }
}

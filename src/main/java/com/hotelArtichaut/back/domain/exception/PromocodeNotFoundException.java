package com.hotelArtichaut.back.domain.exception;

public class PromocodeNotFoundException extends RuntimeException {

    public PromocodeNotFoundException(int id) {
        super("Promocode not found: " + id);
    }

    public PromocodeNotFoundException(String name) {
        super("Promocode not found: " + name);
    }
}
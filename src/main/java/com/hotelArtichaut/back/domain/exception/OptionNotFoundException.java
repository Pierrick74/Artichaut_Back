package com.hotelArtichaut.back.domain.exception;

public class OptionNotFoundException extends RuntimeException {

    public OptionNotFoundException(int id) {
        super("Option not found: " + id);
    }

    public OptionNotFoundException(String name) {
        super("Option not found: " + name);
    }
}
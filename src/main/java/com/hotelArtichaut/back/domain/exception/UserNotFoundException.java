package com.hotelArtichaut.back.domain.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(int id) {
            super("User not found: " + id);
        }
    }


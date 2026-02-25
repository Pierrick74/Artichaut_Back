package com.hotelArtichaut.back.domain.exception;

public class NewsNotFoundException extends RuntimeException {
    public NewsNotFoundException(String message) {
        super("News not found: " + message);
    }

    public NewsNotFoundException(int id) {
        super("News not found: " + id);
    }
}

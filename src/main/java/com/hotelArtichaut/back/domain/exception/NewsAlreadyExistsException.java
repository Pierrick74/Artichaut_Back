package com.hotelArtichaut.back.domain.exception;

public class NewsAlreadyExistsException extends RuntimeException {

    public NewsAlreadyExistsException(String title) {
        super("News déjà présente : " + title);
    }
}
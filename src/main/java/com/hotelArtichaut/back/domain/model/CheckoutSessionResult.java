package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CheckoutSessionResult {
    private final String clientSecret;
    private final String sessionId;
}
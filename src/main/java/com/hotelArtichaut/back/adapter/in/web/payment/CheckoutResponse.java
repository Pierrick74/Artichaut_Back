package com.hotelArtichaut.back.adapter.in.web.payment;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CheckoutResponse {
    private final String clientSecret;
    private final String sessionId;
}
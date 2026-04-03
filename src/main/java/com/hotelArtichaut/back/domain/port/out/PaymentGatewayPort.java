package com.hotelArtichaut.back.domain.port.out;

import com.hotelArtichaut.back.domain.model.CheckoutSessionResult;

public interface PaymentGatewayPort {
    CheckoutSessionResult createCheckoutSession(int amount, String description, String returnUrl);
}
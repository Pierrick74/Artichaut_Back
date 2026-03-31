package com.hotelArtichaut.back.domain.port.in.payment;

import com.hotelArtichaut.back.domain.model.CheckoutSessionResult;

public interface PaymentUseCase {
    CheckoutSessionResult createCheckoutSession(int amount, String description, String returnUrl);
}
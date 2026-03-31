package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.model.CheckoutSessionResult;
import com.hotelArtichaut.back.domain.port.in.payment.PaymentUseCase;
import com.hotelArtichaut.back.domain.port.out.PaymentGatewayPort;

public class PaymentDomainService implements PaymentUseCase {
    private final PaymentGatewayPort paymentGatewayPort;

    public PaymentDomainService(PaymentGatewayPort paymentGatewayPort) {
        this.paymentGatewayPort = paymentGatewayPort;
    }

    @Override
    public CheckoutSessionResult createCheckoutSession(int amount, String description, String returnUrl) {
        return paymentGatewayPort.createCheckoutSession(amount, description, returnUrl);
    }
}
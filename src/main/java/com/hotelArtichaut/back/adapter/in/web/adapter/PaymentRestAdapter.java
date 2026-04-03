package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.payment.CheckoutRequest;
import com.hotelArtichaut.back.adapter.in.web.payment.CheckoutResponse;
import com.hotelArtichaut.back.domain.model.CheckoutSessionResult;
import com.hotelArtichaut.back.domain.port.in.payment.PaymentUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentRestAdapter {

    private final PaymentUseCase paymentUseCase;

    @PostMapping("/create-checkout-session")
    public ResponseEntity<CheckoutResponse> createCheckoutSession(@Valid @RequestBody CheckoutRequest request) {
        CheckoutSessionResult result = paymentUseCase.createCheckoutSession(
                request.getAmount(),
                request.getDescription(),
                request.getReturnUrl()
        );
        return ResponseEntity.ok(new CheckoutResponse(result.getClientSecret(), result.getSessionId()));
    }
}
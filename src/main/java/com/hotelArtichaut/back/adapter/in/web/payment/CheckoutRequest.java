package com.hotelArtichaut.back.adapter.in.web.payment;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {
    @Min(1)
    private int amount;

    @NotBlank
    private String description;

    @NotBlank
    private String returnUrl;
}
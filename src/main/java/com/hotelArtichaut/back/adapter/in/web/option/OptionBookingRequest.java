package com.hotelArtichaut.back.adapter.in.web.option;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OptionBookingRequest {
    private String optionName;
    private int optionQuantity;
}
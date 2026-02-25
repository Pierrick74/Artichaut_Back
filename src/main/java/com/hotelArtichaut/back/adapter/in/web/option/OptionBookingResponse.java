package com.hotelArtichaut.back.adapter.in.web.option;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OptionBookingResponse {
    private int id;
    private int priceOption;
    private String nameOption;
    private String priceMode;
    private int optionQuantity;
    private LocalDate addedDate;
}
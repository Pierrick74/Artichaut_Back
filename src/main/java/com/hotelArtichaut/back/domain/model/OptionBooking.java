package com.hotelArtichaut.back.domain.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptionBooking {
    private Integer id;
    private Integer priceOption;
    private String nameOption;
    private PriceMode priceMode;
    private int optionQuantity;
    private LocalDate addedDate;
}
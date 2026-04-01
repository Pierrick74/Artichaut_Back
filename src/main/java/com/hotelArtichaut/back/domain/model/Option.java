package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Option {
    private int id;
    private int priceOption;
    private String nameOption;
    private PriceMode priceMode;
    private String description;
    private String imageUrl;
}
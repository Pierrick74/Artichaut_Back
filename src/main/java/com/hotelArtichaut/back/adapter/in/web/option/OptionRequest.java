package com.hotelArtichaut.back.adapter.in.web.option;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OptionRequest {
    private int priceOption;
    private String nameOption;
    private String priceMode;
    private String description;
    private String imageUrl;
}
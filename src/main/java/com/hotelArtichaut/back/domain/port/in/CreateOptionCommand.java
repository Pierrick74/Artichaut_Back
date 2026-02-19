package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.PriceMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOptionCommand {
    private int priceOption;
    private String nameOption;
    private PriceMode priceMode;
}
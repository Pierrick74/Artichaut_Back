package com.hotelArtichaut.back.adapter.in.web.promocode;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromocodeRequest {
    private String name;
    private Float reduction;
    private LocalDate startDate;
    private LocalDate endDate;
}

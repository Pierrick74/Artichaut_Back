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
public class Promocode {
    private int id;
    private String name;
    private float reduction;
    private LocalDate beginDate;
    private LocalDate endDate;
}

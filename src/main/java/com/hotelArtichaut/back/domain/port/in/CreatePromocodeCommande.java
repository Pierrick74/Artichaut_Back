package com.hotelArtichaut.back.domain.port.in;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePromocodeCommande {
    private String name;
    private Float reduction;
    private LocalDate startDate;
    private LocalDate endDate;
}

package com.hotelArtichaut.back.domain.port.in;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingCommand {
    private int clientId;
    private int roomId;
    private LocalDate beginDate;
    private LocalDate endDate;
    private Integer personCount;
    private Boolean isPro;
    private String promocodeName;
}
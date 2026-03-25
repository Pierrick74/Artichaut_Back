package com.hotelArtichaut.back.adapter.in.web.booking;

import com.hotelArtichaut.back.adapter.in.web.option.OptionBookingRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
    private int clientId;
    private String roomType;
    private LocalDate beginDate;
    private LocalDate endDate;
    private Integer personCount;
    private Boolean isPro;
    private String promocodeName;
    private List<OptionBookingRequest> optionBookings;
}
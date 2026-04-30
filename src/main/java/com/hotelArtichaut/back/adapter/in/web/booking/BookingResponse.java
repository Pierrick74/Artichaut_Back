package com.hotelArtichaut.back.adapter.in.web.booking;

import com.hotelArtichaut.back.adapter.in.web.option.OptionBookingResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private int id;
    private int clientId;
    private String clientName;
    private int roomId;
    private LocalDate beginDate;
    private LocalDate endDate;
    private Integer personCount;
    private Integer bookingPrice;
    private String paymentStatus;
    private String promocode;
    private List<OptionBookingResponse> optionBookings;
}
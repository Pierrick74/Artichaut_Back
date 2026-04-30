package com.hotelArtichaut.back.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private int id;
    private int idClient;
    private int idRoom;
    private String roomTypeName;
    private LocalDate beginDate;
    private LocalDate endDate;
    private int personCount;
    private int bookingPrice;
    private boolean isPayed;
    private boolean isPro;
    private int idPromoCode;
    private String promocodeName;
    private PaymentStatus paymentStatus;
    private String payementToken;
    private String clientName;
    @Builder.Default
    private List<OptionBooking> optionBookings = new ArrayList<>();
}
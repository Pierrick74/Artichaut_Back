package com.hotelArtichaut.back.domain.port.in.booking;

import com.hotelArtichaut.back.domain.model.Booking;

import java.util.List;

public interface BookingQueryUseCase {
    Booking getById(int id);
    List<Booking> getByClient(int clientId);
    List<Booking> getAll();
    int getCalculatedPrice(int bookingId);
}
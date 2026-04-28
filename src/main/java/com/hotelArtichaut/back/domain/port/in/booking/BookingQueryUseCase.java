package com.hotelArtichaut.back.domain.port.in.booking;

import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.RoomTypeAvailability;

import java.time.LocalDate;
import java.util.List;

public interface BookingQueryUseCase {
    Booking getById(int id);
    List<Booking> getByClient(int clientId);
    List<Booking> getAll();
    int getCalculatedPrice(int bookingId);
    List<RoomTypeAvailability> getAvailabilityByPeriod(LocalDate beginDate, LocalDate endDate);
    List<Booking> getActiveOnDate(LocalDate date);
}
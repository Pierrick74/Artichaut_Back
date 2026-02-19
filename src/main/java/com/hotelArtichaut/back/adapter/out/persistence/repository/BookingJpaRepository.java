package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.port.in.CreateBookingCommand;

import java.util.List;
import java.util.Optional;

public interface BookingJpaRepository {

    Booking create(CreateBookingCommand command);
    Booking update(int id, CreateBookingCommand command);
    Optional<Booking> findById(int id);
    List<Booking> findAll();
    void deleteById(int id);
    Booking save(Booking booking);
}
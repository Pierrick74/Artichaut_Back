package com.hotelArtichaut.back.adapter.out.persistence.repository.booking;

import com.hotelArtichaut.back.domain.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingJpaRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(int id);
    List<Booking> findAll();
    void deleteById(int id);
}
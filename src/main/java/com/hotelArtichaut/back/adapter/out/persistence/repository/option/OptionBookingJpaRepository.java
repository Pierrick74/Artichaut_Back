package com.hotelArtichaut.back.adapter.out.persistence.repository.option;

import com.hotelArtichaut.back.domain.model.OptionBooking;

import java.util.List;
import java.util.Optional;

public interface OptionBookingJpaRepository {
    OptionBooking save(int bookingId, OptionBooking optionBooking);
    Optional<OptionBooking> findById(int id);
    List<OptionBooking> findByBookingId(int bookingId);
    void deleteById(int id);
}
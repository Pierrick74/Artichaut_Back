package com.hotelArtichaut.back.adapter.out.persistence.repository.booking;

import com.hotelArtichaut.back.domain.model.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingJpaRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(int id);
    List<Booking> findAll();
    void deleteById(int id);
    List<Booking> findByIdClient(int idClient);
    boolean existsConflictForRoom(int idRoom, LocalDate beginDate, LocalDate endDate);
    boolean existsConflictForClient(int idClient, LocalDate beginDate, LocalDate endDate);
    List<Integer> findBookedRoomIdsByPeriod(LocalDate beginDate, LocalDate endDate);
    List<Booking> findActiveOnDate(LocalDate date);
}
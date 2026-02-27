package com.hotelArtichaut.back.adapter.out.persistence.repository.booking;

import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingSpringDataRepository extends JpaRepository<BookingJpaEntity, Integer> {

    boolean existsByRoom_IdRoomAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
            int idRoom, LocalDate endDate, LocalDate beginDate);

    boolean existsByIdClientAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
            int idClient, LocalDate endDate, LocalDate beginDate);

    List<BookingJpaEntity> findByIdClient(int idClient);
}
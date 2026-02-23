package com.hotelArtichaut.back.adapter.out.persistence.repository.booking;

import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingSpringDataRepository extends JpaRepository<BookingJpaEntity, Integer> {

    List<BookingJpaEntity> findByIdRoomAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
            int idRoom, LocalDate endDate, LocalDate beginDate);
}
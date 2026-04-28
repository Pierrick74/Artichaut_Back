package com.hotelArtichaut.back.adapter.out.persistence.repository.booking;

import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingSpringDataRepository extends JpaRepository<BookingJpaEntity, Integer> {

    boolean existsByRoom_IdRoomAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
            int idRoom, LocalDate endDate, LocalDate beginDate);

    boolean existsByIdClientAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
            int idClient, LocalDate endDate, LocalDate beginDate);

    List<BookingJpaEntity> findByIdClient(int idClient);

    @Query("SELECT DISTINCT b.room.idRoom FROM BookingJpaEntity b WHERE b.beginDate < :endDate AND b.endDate > :beginDate")
    List<Integer> findBookedRoomIdsByPeriod(@Param("beginDate") LocalDate beginDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM BookingJpaEntity b WHERE b.beginDate <= :date AND b.endDate > :date")
    List<BookingJpaEntity> findActiveOnDate(@Param("date") LocalDate date);
}
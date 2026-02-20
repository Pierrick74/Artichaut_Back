package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionBookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OptionBookingSpringDataRepository extends JpaRepository<OptionBookingJpaEntity, Integer> {

    List<OptionBookingJpaEntity> findByBookingId(int bookingId);
}
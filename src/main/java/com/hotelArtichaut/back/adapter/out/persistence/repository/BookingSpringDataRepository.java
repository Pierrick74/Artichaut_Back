package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingSpringDataRepository extends JpaRepository<BookingJpaEntity, Integer> {
}
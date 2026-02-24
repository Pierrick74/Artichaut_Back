package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomTypeSpringDataRepository extends JpaRepository<RoomTypeJpaEntity, Integer> {
    boolean existsByTypeName(String typeName);
}

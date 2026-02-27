package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoomTypeSpringDataRepository extends JpaRepository<RoomTypeJpaEntity, Integer> {
    boolean existsByTypeName(String typeName);
    Optional<RoomTypeJpaEntity> findByTypeNameIgnoreCase(String typeName);
}

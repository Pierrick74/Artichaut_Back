package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomSpringDataRepository extends JpaRepository<RoomJpaEntity, Integer> {

    List<RoomJpaEntity> findByIsAvailable(boolean isAvailable);

    List<RoomJpaEntity> findByIdType(int idType);

    List<RoomJpaEntity> findByRoomNumber(int roomNumber);

    List<RoomJpaEntity> findByIdTypeAndIsAvailableTrue(int idType);
}
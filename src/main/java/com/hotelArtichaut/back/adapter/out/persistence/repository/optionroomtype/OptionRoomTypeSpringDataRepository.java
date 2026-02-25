package com.hotelArtichaut.back.adapter.out.persistence.repository.optionroomtype;

import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionRoomTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OptionRoomTypeSpringDataRepository extends JpaRepository<OptionRoomTypeJpaEntity, Integer> {
    List<OptionRoomTypeJpaEntity> findByIdType(int idType);
    List<OptionRoomTypeJpaEntity> findByIdOption(int idOption);
    Optional<OptionRoomTypeJpaEntity> findByIdTypeAndIdOption(int idType, int idOption);
}
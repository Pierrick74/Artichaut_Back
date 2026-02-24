package com.hotelArtichaut.back.adapter.out.persistence.repository.option;

import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OptionSpringDataRepository extends JpaRepository<OptionJpaEntity, Integer> {

    Optional<OptionJpaEntity> findByNameOption(String nameOption);
    void deleteByNameOption(String nameOption);
}
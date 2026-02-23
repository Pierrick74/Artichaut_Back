package com.hotelArtichaut.back.adapter.out.persistence.repository.promocode;

import com.hotelArtichaut.back.adapter.out.persistence.entity.PromocodeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PromocodeSpringDataRepository extends JpaRepository<PromocodeJpaEntity, Integer> {

    Optional<PromocodeJpaEntity> findByName(String name);
}
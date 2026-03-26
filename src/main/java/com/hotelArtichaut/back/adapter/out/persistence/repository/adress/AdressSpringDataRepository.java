package com.hotelArtichaut.back.adapter.out.persistence.repository.adress;

import com.hotelArtichaut.back.adapter.out.persistence.entity.AdressJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdressSpringDataRepository extends JpaRepository<AdressJpaEntity, Integer> {
}

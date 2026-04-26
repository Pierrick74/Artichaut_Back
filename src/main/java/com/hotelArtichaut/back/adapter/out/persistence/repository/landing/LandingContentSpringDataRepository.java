package com.hotelArtichaut.back.adapter.out.persistence.repository.landing;

import com.hotelArtichaut.back.adapter.out.persistence.entity.LandingContentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LandingContentSpringDataRepository extends JpaRepository<LandingContentJpaEntity, Integer> {
}

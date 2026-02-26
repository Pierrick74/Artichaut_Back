package com.hotelArtichaut.back.adapter.out.persistence.repository.client;

import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientSpringdataRepository extends JpaRepository<ClientJpaEntity, Integer> {
}

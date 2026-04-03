package com.hotelArtichaut.back.adapter.out.persistence.repository.client;

import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ClientSpringDataRepository extends JpaRepository<ClientJpaEntity, Integer> {

    @Query("SELECT c FROM ClientJpaEntity c WHERE c.user.emailUser = :email")
    Optional<ClientJpaEntity> findByUserEmail(String email);
}

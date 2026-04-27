package com.hotelArtichaut.back.adapter.out.persistence.repository.client;

import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientSpringDataRepository extends JpaRepository<ClientJpaEntity, Integer> {
    java.util.Optional<ClientJpaEntity> findByUser_IdUser(int userId);

    List<ClientJpaEntity> findByIsReviewPublishedClientTrueOrderByReviewCreatedAtClientDesc(Pageable pageable);
}

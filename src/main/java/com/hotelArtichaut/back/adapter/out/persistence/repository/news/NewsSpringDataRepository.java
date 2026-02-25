package com.hotelArtichaut.back.adapter.out.persistence.repository.news;

import com.hotelArtichaut.back.adapter.out.persistence.entity.NewsJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NewsSpringDataRepository extends JpaRepository<NewsJpaEntity, Integer> {
    Optional<NewsJpaEntity> findByNewsTitle(String newsTitle);
    void deleteByNewsTitle(String newsTitle);
}
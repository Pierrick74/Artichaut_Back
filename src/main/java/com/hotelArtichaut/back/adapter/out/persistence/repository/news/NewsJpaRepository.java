package com.hotelArtichaut.back.adapter.out.persistence.repository.news;

import com.hotelArtichaut.back.domain.model.News;

import java.util.List;
import java.util.Optional;

public interface NewsJpaRepository {
    News save(News news);
    Optional<News> findById(int id);
    Optional<News> findByTitle(String title);
    List<News> findAll();
    void deleteById(int id);
    void deleteByTitle(String title);
}
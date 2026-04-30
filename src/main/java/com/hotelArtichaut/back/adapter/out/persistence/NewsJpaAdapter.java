package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.NewsJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.news.NewsJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.news.NewsSpringDataRepository;
import com.hotelArtichaut.back.domain.model.News;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NewsJpaAdapter implements NewsJpaRepository {

    private final NewsSpringDataRepository newsSpringDataRepository;

    @Override
    public News save(News news) {
        NewsJpaEntity entity = toEntity(news);
        NewsJpaEntity saved = newsSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<News> findById(int id) {
        return newsSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<News> findByTitle(String title) {
        return newsSpringDataRepository.findByNewsTitle(title).map(this::toDomain);
    }

    @Override
    public List<News> findAll() {
        return newsSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(int id) {
        newsSpringDataRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByTitle(String title) {
        newsSpringDataRepository.deleteByNewsTitle(title);
    }

    private NewsJpaEntity toEntity(News news) {
        return new NewsJpaEntity(
                news.getId(),
                news.getNewsTitle(),
                news.getNewsText(),
                news.getPublicationDate(),
                news.getEventDate(),
                news.getIsPublished(),
                news.getImageUrl()
        );
    }

    private News toDomain(NewsJpaEntity entity) {
        return new News(
                entity.getId(),
                entity.getNewsTitle(),
                entity.getNewsText(),
                entity.getPublicationDate(),
                entity.getEventDate(),
                entity.getIsPublished(),
                entity.getImageUrl()
        );
    }
}
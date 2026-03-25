package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.news.NewsJpaRepository;
import com.hotelArtichaut.back.domain.exception.NewsAlreadyExistsException;
import com.hotelArtichaut.back.domain.exception.NewsNotFoundException;
import com.hotelArtichaut.back.domain.model.News;
import com.hotelArtichaut.back.domain.port.in.news.NewsCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.news.NewsQueryUseCase;

import java.time.LocalDate;
import java.util.List;

public class NewsDomainService implements NewsCommandUseCase, NewsQueryUseCase {

    private final NewsJpaRepository newsJpaRepository;

    public NewsDomainService(NewsJpaRepository newsJpaRepository) {
        this.newsJpaRepository = newsJpaRepository;
    }

    @Override
    public News save(News news) {
        newsJpaRepository.findByTitle(news.getNewsTitle())
                .ifPresent(existing -> {
                    throw new NewsAlreadyExistsException(news.getNewsTitle());
                });
        return newsJpaRepository.save(news);
    }

    @Override
    public void deleteById(int id) {
        newsJpaRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(id));
        newsJpaRepository.deleteById(id);
    }

    @Override
    public void deleteByTitle(String title) {
        newsJpaRepository.findByTitle(title)
                .orElseThrow(() -> new NewsNotFoundException(title));
        newsJpaRepository.deleteByTitle(title);
    }

    @Override
    public News update(int id, News news) {
        newsJpaRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(id));
        newsJpaRepository.findByTitle(news.getNewsTitle())
                .filter(existing -> existing.getId() != id)
                .ifPresent(existing -> {
                    throw new NewsAlreadyExistsException(news.getNewsTitle());
                });
        news.setId(id);
        return newsJpaRepository.save(news);
    }

    @Override
    public News getById(int id) {
        return newsJpaRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(id));
    }

    @Override
    public News getByTitle(String title) {
        return newsJpaRepository.findByTitle(title)
                .orElseThrow(() -> new NewsNotFoundException(title));
    }

    @Override
    public List<News> getAll() {
        return newsJpaRepository.findAll();
    }

    @Override
    public News updatePublished(int id, Boolean isPublished) {
        News news = newsJpaRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(id));
        news.setIsPublished(isPublished);
        if (isPublished) {
            news.setPublicationDate(LocalDate.now());
        }
        return newsJpaRepository.save(news);
    }
}
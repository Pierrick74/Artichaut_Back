package com.hotelArtichaut.back.domain.port.in.news;

import com.hotelArtichaut.back.domain.model.News;

public interface NewsCommandUseCase {
    News save(News news);
    void deleteById(int id);
    void deleteByTitle(String title);
    News update(int id, News news);
    News updatePublished(int id, Boolean isPublished);
}

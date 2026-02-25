package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.News;

public interface NewsCommandUseCase {
    News save(News news);
    void deleteById(int id);
    News update(int id, News news);
    News updatePublished(int id, Boolean isPublished);
}

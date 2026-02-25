package com.hotelArtichaut.back.domain.port.in.news;
import com.hotelArtichaut.back.domain.model.News;

import java.util.List;

public interface NewsQueryUseCase {
    News getById(int id);
    News getByTitle(String name);
    List<News> getAll();
}

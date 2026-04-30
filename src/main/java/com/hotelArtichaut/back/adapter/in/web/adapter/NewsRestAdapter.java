package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.news.NewsRequest;
import com.hotelArtichaut.back.adapter.in.web.news.NewsResponse;
import com.hotelArtichaut.back.adapter.in.web.news.PublishRequest;
import com.hotelArtichaut.back.domain.model.News;
import com.hotelArtichaut.back.domain.port.in.news.NewsCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.news.NewsQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsRestAdapter {

    private final NewsCommandUseCase newsCommandUseCase;
    private final NewsQueryUseCase newsQueryUseCase;

    @GetMapping
    public ResponseEntity<List<NewsResponse>> getAll() {
        List<NewsResponse> news = newsQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(news);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<NewsResponse> create(@RequestBody NewsRequest request) {
        News news = new News(
                0,
                request.getNewsTitle(),
                request.getNewsText(),
                request.getPublicationDate(),
                request.getEventDate(),
                request.getIsPublished(),
                request.getImageUrl()
        );
        News saved = newsCommandUseCase.save(news);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<NewsResponse> update(@PathVariable int id, @RequestBody NewsRequest request) {
        News news = new News(
                0,
                request.getNewsTitle(),
                request.getNewsText(),
                request.getPublicationDate(),
                request.getEventDate(),
                request.getIsPublished(),
                request.getImageUrl()
        );
        News updated = newsCommandUseCase.update(id, news);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PatchMapping("/{id}/publish")
    public ResponseEntity<NewsResponse> updatePublished(@PathVariable int id, @RequestBody PublishRequest request) {
        News updated = newsCommandUseCase.updatePublished(id, request.getIsPublished());
        return ResponseEntity.ok(toResponse(updated));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        newsCommandUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NewsResponse> getById(@PathVariable int id) {
        News news = newsQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(news));
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<NewsResponse> getByName(@PathVariable String title) {
        News news = newsQueryUseCase.getByTitle(title);
        return ResponseEntity.ok(toResponse(news));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/title/{title}")
    public ResponseEntity<Void> delete(@PathVariable String title) {
        newsCommandUseCase.deleteByTitle(title);
        return ResponseEntity.noContent().build();
    }

    private NewsResponse toResponse(News news) {
        return new NewsResponse(
                news.getId(),
                news.getNewsTitle(),
                news.getNewsText(),
                news.getPublicationDate(),
                news.getEventDate(),
                news.getIsPublished(),
                news.getImageUrl()
        );
    }
}

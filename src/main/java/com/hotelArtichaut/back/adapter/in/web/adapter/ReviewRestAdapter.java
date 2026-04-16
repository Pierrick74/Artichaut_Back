package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.review.ReviewPublicResponse;
import com.hotelArtichaut.back.domain.model.PublicReview;
import com.hotelArtichaut.back.domain.port.in.review.ReviewQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewRestAdapter {

    private final ReviewQueryUseCase reviewQueryUseCase;

    @GetMapping("/published")
    public ResponseEntity<List<ReviewPublicResponse>> getPublished(
            @RequestParam(defaultValue = "3") int limit) {
        List<ReviewPublicResponse> responses = reviewQueryUseCase.getPublished(limit).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    private ReviewPublicResponse toResponse(PublicReview review) {
        return new ReviewPublicResponse(
                review.getId(),
                review.getTitle(),
                review.getText(),
                review.getNote(),
                review.getCreatedAt(),
                review.getDisplayName()
        );
    }
}

package com.hotelArtichaut.back.domain.port.in.review;

import com.hotelArtichaut.back.domain.model.PublicReview;

import java.util.List;

public interface ReviewQueryUseCase {
    List<PublicReview> getPublished(int limit);
}

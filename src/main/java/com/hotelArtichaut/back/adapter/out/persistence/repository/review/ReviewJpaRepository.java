package com.hotelArtichaut.back.adapter.out.persistence.repository.review;

import com.hotelArtichaut.back.domain.model.PublicReview;

import java.util.List;

public interface ReviewJpaRepository {
    List<PublicReview> findPublished(int limit);
}

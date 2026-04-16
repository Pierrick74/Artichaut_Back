package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.review.ReviewJpaRepository;
import com.hotelArtichaut.back.domain.model.PublicReview;
import com.hotelArtichaut.back.domain.port.in.review.ReviewQueryUseCase;

import java.util.List;

public class ReviewDomainService implements ReviewQueryUseCase {

    private final ReviewJpaRepository reviewJpaRepository;

    public ReviewDomainService(ReviewJpaRepository reviewJpaRepository) {
        this.reviewJpaRepository = reviewJpaRepository;
    }

    @Override
    public List<PublicReview> getPublished(int limit) {
        return reviewJpaRepository.findPublished(limit);
    }
}

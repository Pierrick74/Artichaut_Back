package com.hotelArtichaut.back.adapter.out.persistence.repository.landing;

import com.hotelArtichaut.back.domain.model.LandingContent;

import java.util.Optional;

public interface LandingContentJpaRepository {
    Optional<LandingContent> find();
    LandingContent save(LandingContent landingContent);
}

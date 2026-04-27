package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.LandingContentJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.landing.LandingContentJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.landing.LandingContentSpringDataRepository;
import com.hotelArtichaut.back.domain.model.LandingContent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LandingContentJpaAdapter implements LandingContentJpaRepository {

    private static final int SINGLETON_ID = 1;

    private final LandingContentSpringDataRepository springDataRepository;

    @Override
    public Optional<LandingContent> find() {
        return springDataRepository.findById(SINGLETON_ID).map(this::toDomain);
    }

    @Override
    public LandingContent save(LandingContent landingContent) {
        LandingContentJpaEntity entity = LandingContentJpaEntity.builder()
                .id(SINGLETON_ID)
                .content(landingContent.getContent())
                .updatedAt(LocalDateTime.now())
                .build();
        LandingContentJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    private LandingContent toDomain(LandingContentJpaEntity entity) {
        return new LandingContent(entity.getId(), entity.getContent(), entity.getUpdatedAt());
    }
}

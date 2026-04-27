package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.landing.LandingContentJpaRepository;
import com.hotelArtichaut.back.domain.model.LandingContent;
import com.hotelArtichaut.back.domain.port.in.landing.LandingContentCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.landing.LandingContentQueryUseCase;

import java.time.LocalDateTime;

public class LandingContentDomainService implements LandingContentQueryUseCase, LandingContentCommandUseCase {

    private static final String DEFAULT_CONTENT = """
            {
              "promoBanner": { "enabled": true, "message": "Offre speciale : -20% sur votre prochaine nuit" },
              "hero": {
                "title": "L'Artichaut",
                "subtitle": "Une parenthese raffinee au coeur des saveurs",
                "primaryCta": "Reserver",
                "secondaryCta": "Decouvrir"
              },
              "manifesto": {
                "kicker": "L'art de recevoir",
                "text": "Depuis plus de trente ans, L'Artichaut cultive une idee simple : offrir a chacun de nos hotes un moment suspendu."
              },
              "advantages": {
                "kicker": "Nos attentions",
                "title": "Une hospitalite sur mesure",
                "items": []
              },
              "reviews": { "kicker": "Ils nous ont confie leur sejour" },
              "news": { "kicker": "Journal de la maison", "title": "Actualites & rendez-vous" }
            }
            """;

    private final LandingContentJpaRepository repository;

    public LandingContentDomainService(LandingContentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public LandingContent get() {
        return repository.find().orElseGet(this::createDefault);
    }

    @Override
    public LandingContent update(String content) {
        LandingContent landingContent = new LandingContent(1, content, LocalDateTime.now());
        return repository.save(landingContent);
    }

    private LandingContent createDefault() {
        LandingContent defaultContent = new LandingContent(1, DEFAULT_CONTENT, LocalDateTime.now());
        return repository.save(defaultContent);
    }
}

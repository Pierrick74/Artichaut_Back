package com.hotelArtichaut.back.adapter.in.web.landing;

import java.util.List;

public record LandingContentDto(
        PromoBanner promoBanner,
        Hero hero,
        Manifesto manifesto,
        Advantages advantages,
        ReviewsHeading reviews,
        NewsHeading news
) {
    public record PromoBanner(boolean enabled, String message) {}

    public record Hero(String title, String subtitle, String primaryCta, String secondaryCta) {}

    public record Manifesto(String kicker, String text) {}

    public record Advantages(String kicker, String title, List<Advantage> items) {}

    public record Advantage(String icon, String title, String description) {}

    public record ReviewsHeading(String kicker) {}

    public record NewsHeading(String kicker, String title) {}
}

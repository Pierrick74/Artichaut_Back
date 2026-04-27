package com.hotelArtichaut.back.domain.port.in.landing;

import com.hotelArtichaut.back.domain.model.LandingContent;

public interface LandingContentCommandUseCase {
    LandingContent update(String content);
}

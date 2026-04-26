package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelArtichaut.back.adapter.in.web.landing.LandingContentDto;
import com.hotelArtichaut.back.domain.model.LandingContent;
import com.hotelArtichaut.back.domain.port.in.landing.LandingContentCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.landing.LandingContentQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/api/landing/content")
@RequiredArgsConstructor
public class LandingContentRestAdapter {

    private final LandingContentQueryUseCase queryUseCase;
    private final LandingContentCommandUseCase commandUseCase;
    private final ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<LandingContentDto> get() {
        LandingContent content = queryUseCase.get();
        return ResponseEntity.ok(toDto(content.getContent()));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping
    public ResponseEntity<LandingContentDto> update(@RequestBody LandingContentDto dto) {
        String json = toJson(dto);
        LandingContent saved = commandUseCase.update(json);
        return ResponseEntity.ok(toDto(saved.getContent()));
    }

    private LandingContentDto toDto(String json) {
        try {
            return objectMapper.readValue(json, LandingContentDto.class);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(BAD_REQUEST, "Contenu landing mal forme", e);
        }
    }

    private String toJson(LandingContentDto dto) {
        try {
            return objectMapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(BAD_REQUEST, "Impossible de serialiser le contenu landing", e);
        }
    }
}

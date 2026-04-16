package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LandingContent {
    private int id;
    private String content;
    private LocalDateTime updatedAt;
}

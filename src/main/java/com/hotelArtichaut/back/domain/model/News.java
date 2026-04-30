package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class News {
    private int id;
    private String newsTitle;
    private String newsText;
    private LocalDate publicationDate;
    private LocalDate eventDate;
    private Boolean isPublished;
    private String imageUrl;
}
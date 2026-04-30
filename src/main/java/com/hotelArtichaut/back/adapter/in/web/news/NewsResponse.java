package com.hotelArtichaut.back.adapter.in.web.news;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsResponse {
    private int id;
    private String newsTitle;
    private String newsText;
    private LocalDate publicationDate;
    private LocalDate eventDate;
    private Boolean isPublished;
    private String imageUrl;
}

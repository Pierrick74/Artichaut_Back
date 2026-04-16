package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicReview {
    private int id;
    private String title;
    private String text;
    private int note;
    private LocalDate createdAt;
    private String displayName;
}

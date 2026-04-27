package com.hotelArtichaut.back.adapter.in.web.review;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewPublicResponse {
    private int id;
    private String title;
    private String text;
    private int note;
    private LocalDate createdAt;
    private String displayName;
}

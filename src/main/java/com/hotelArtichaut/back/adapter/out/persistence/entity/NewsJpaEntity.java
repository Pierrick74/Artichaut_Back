package com.hotelArtichaut.back.adapter.out.persistence.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Index;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "news", indexes = {
    @Index(name = "idx_news_title", columnList = "newsTitle")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String newsTitle;

    @Column(nullable = false)
    private String newsText;

    private LocalDate publicationDate;

    private LocalDate eventDate;

    @Column(nullable = false)
    private Boolean isPublished;

    @Column
    private String imageUrl;
}
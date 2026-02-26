package com.hotelArtichaut.back.adapter.out.persistence.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "client")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idClient;

    @Column(nullable = false)
    private LocalDate birthdayClient;

    @Column(nullable = false)
    private int idPersonalAdressClient;

    @Column(nullable = false)
    private int idProfessionalAdressClient;

    @Column(nullable = false)
    private int phoneNumberClient;

    @Column(nullable = true)
    private String reviewTitleClient;

    @Column(nullable = true)
    private String reviewTextClient;

    @Column(nullable = true)
    private int reviewNoteClient;

    @Column(nullable = false)
    private int nbBookingClient;

    @Column(nullable = false)
    private LocalDate gdprConsentDate;

    @Column(nullable = false)
    private LocalDate dataRetentionLimit;

    @Column(nullable = false)
    private boolean isAnonymized;

    @Column(nullable = false)
    private boolean isReviewPublished;



}

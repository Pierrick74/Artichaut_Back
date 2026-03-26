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

    @OneToOne
    @JoinColumn(name = "id_user", nullable = false, unique = true)
    private UserJpaEntity user;

    @Column(nullable = false)
    private LocalDate birthdayClient;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_personal_adress_client")
    private AdressJpaEntity personalAdressClient;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_professional_adress_client")
    private AdressJpaEntity professionalAdressClient;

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
    private LocalDate gdprConsentDateClient;

    @Column(nullable = false)
    private LocalDate dataRetentionLimitClient;

    @Column(nullable = false)
    private boolean isAnonymizedClient;

    @Column(nullable = true)
    private LocalDate reviewCreatedAtClient;

    @Column(nullable = false)
    private boolean isReviewPublishedClient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private com.hotelArtichaut.back.domain.model.GenderClient genderClient;



}

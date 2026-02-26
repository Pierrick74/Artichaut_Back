package com.hotelArtichaut.back.domain.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    private int idClient;
    private LocalDate birthdayClient;
    private int idPersonalAdressClient;
    private int idProfessionalAdressClient;
    private int phoneNumberClient;
    private String reviewTitleClient;
    private String reviewTextClient;
    private int reviewNoteClient;
    private int nbBookingClient;
    private LocalDate gdprConsentDateClient;
    private LocalDate dataRetentionLimitClient;
    private boolean isAnonymizedClient;
    private LocalDate reviewCreatedAtClient;
    private boolean isReviewPublishedClient;
    private GenderClient genderClient;
}

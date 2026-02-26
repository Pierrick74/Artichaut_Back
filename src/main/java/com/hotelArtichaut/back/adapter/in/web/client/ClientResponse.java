package com.hotelArtichaut.back.adapter.in.web.client;

import com.hotelArtichaut.back.domain.model.GenderClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor

public class ClientResponse {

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
    private boolean reviewIsPublishedClient;
    private GenderClient genderClient;
}

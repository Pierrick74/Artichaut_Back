package com.hotelArtichaut.back.adapter.in.web.client;

import com.hotelArtichaut.back.adapter.in.web.adress.Adress;
import com.hotelArtichaut.back.domain.model.GenderClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ClientRequest {
    private int idUser;
    private String nameClient;
    private String surnameClient;
    private String emailClient;
    private String passwordClient;
    private LocalDate birthdayClient;
    private Adress personalAdressClient;
    private Adress professionalAdressClient;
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

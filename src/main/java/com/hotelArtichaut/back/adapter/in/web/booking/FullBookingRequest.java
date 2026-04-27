package com.hotelArtichaut.back.adapter.in.web.booking;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.hotelArtichaut.back.adapter.in.web.option.OptionBookingRequest;
import com.hotelArtichaut.back.domain.model.GenderClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FullBookingRequest {

    // Client info
    @JsonDeserialize(using = GenderClientDeserializer.class)
    private GenderClient genderClient;
    private String prenom;
    private String nom;
    private String indicatif;
    private String telephone;
    private String email;
    private String pays;
    private boolean adressePro;
    private String adresse;
    private String adresseComplementaire;
    private String codePostal;
    private String ville;
    private String societe;

    private LocalDate birthdayClient;

    // Booking info
    private LocalDate beginDate;
    private LocalDate endDate;
    private int nombrePersonnes;
    private String roomType;
    private List<OptionBookingRequest> options;
    private String promocode;
}
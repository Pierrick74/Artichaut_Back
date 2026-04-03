package com.hotelArtichaut.back.adapter.in.web.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    @NotBlank(message = "Le prénom est obligatoire")
    private String nameUser;

    @NotBlank(message = "Le nom est obligatoire")
    private String surnameUser;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email est invalide")
    private String emailUser;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String passwordUser;
}

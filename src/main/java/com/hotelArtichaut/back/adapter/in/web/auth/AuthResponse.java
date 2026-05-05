package com.hotelArtichaut.back.adapter.in.web.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private long expiresIn;
    private int idUser;
    private Integer idClient;
    private String nameUser;
    private String surnameUser;
    private String role;
}

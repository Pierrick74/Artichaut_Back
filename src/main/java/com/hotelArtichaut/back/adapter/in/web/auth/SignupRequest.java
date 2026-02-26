package com.hotelArtichaut.back.adapter.in.web.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    private String nameUser;
    private String surnameUser;
    private String emailUser;
    private String passwordUser;
}

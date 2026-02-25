package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.domain.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class UserRequest {
    private String nameUser;
    private String surnameUser;
    private String emailUser;
    private String passwordUser;
    private UserRole userRole;

}

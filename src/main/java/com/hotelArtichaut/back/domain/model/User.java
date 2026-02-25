package com.hotelArtichaut.back.domain.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private int idUser;
    private String nameUser;
    private String surnameUser;
    private String emailUser;
    private String passwordUser;
    private UserRole userRole;
}

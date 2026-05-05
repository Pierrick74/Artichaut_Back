package com.hotelArtichaut.back.adapter.in.web.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserMeUpdateRequest {
    private String nameUser;
    private String surnameUser;
    private String emailUser;
    private String passwordUser;
}

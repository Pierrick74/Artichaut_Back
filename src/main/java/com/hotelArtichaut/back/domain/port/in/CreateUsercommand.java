package com.hotelArtichaut.back.domain.port.in;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUsercommand {
    private int id_user;
    private String nameUser;
    private String surnameUser;
    private String emailUser;
    private String passwordUser;

}

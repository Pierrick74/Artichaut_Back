package com.hotelArtichaut.back.domain.port.in;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserCommand {
    private int id_user;
    private String nameUser;
    private String surnameUser;
    private String emailUser;
    private String passwordUser;
}

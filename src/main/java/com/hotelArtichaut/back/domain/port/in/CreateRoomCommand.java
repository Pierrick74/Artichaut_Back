package com.hotelArtichaut.back.domain.port.in;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRoomCommand {
    private int idRoom;
    private int roomNumber;
    private int idType;
    private boolean isAvailable;
}

package com.hotelArtichaut.back.domain.port.in;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor


public class CreateRoomCommand {
    private int idRoom;
    private int idType;
    private int roomNumber;
    private boolean isAvailable;
}


/*
* public class CreateRoomCommand {

    private final int roomNumber;
    private final int idType;

    public CreateRoomCommand(int roomNumber, int idType) {
        this.roomNumber = roomNumber;
        this.idType = idType;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public int getIdType() {
        return idType;
    }
}
*
*
*
* */



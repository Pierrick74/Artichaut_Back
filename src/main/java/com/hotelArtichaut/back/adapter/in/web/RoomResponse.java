package com.hotelArtichaut.back.adapter.in.web;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RoomResponse {
    private int idRoom;
    private int roomNumber;
    private int idType;
    private boolean isAvailable;
}

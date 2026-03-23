package com.hotelArtichaut.back.adapter.in.web.room;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {
    private int idRoom;
    private int roomNumber;
    private boolean isAvailable;
    private int idType;
    private String typeName;
    private int priceRoom;
    private int capacityRoom;
    private int sizeRoom;
}
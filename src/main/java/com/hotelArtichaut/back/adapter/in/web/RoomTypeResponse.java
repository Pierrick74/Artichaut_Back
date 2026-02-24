package com.hotelArtichaut.back.adapter.in.web;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeResponse {

    private int idType;
    private String typeName;
    private int priceRoom;
    private int capacityRoom;
    private int sizeRoom;
}

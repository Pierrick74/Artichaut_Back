package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomType {

    private int idType;
    private String typeName;
    private int priceRoom;
    private int capacityRoom;
    private int sizeRoom;

}

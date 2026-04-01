package com.hotelArtichaut.back.domain.port.in;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor


public class CreateRoomTypeCommand {

    //private Integer idType;
    private String typeName;
    private Integer priceRoom;
    private Integer capacityRoom;
    private Integer sizeRoom;
    private String imageUrl;
}

package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.adapter.in.web.option.OptionResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeResponse {

    private int idType;
    private String typeName;
    private int priceRoom;
    private int capacityRoom;
    private int sizeRoom;
    private String imageUrl;
    private List<OptionResponse> options;
}

package com.hotelArtichaut.back.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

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
    private String imageUrl;
    @Builder.Default
    private List<Option> options = new ArrayList<>();

}

package com.hotelArtichaut.back.adapter.in.web.booking;

import com.hotelArtichaut.back.domain.model.RoomType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeAvailabilityResponse {

    private RoomType roomType;
    private int totalRooms;
    private int availableRooms;

}
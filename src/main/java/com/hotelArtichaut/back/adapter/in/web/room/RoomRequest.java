package com.hotelArtichaut.back.adapter.in.web.room;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequest {
    private int roomNumber;
    private int idType;
    private boolean available;
}
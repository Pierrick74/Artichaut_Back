package com.hotelArtichaut.back.domain.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    private int idRoom;
    private int roomNumber;
    private boolean isAvailable;
    private RoomType roomType;
}
package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.RoomType;

public interface RoomTypeCommandUseCase {
    RoomType create(CreateRoomTypeCommand command);
    RoomType update(int idType, CreateRoomTypeCommand command);
    void delete(int idType);
}
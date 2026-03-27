package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.Room;

public interface RoomCommandUseCase {
    Room create(CreateRoomCommand command);
    Room update(int idRoom, CreateRoomCommand command);
    void delete(int idRoom);
    Room updateAvailability(int idRoom, boolean available);
    Room updateRoomType(int idRoom, int typeId);
}

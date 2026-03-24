package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.Room;

public interface RoomCommandUseCase {
    Room create (CreateRoomCommand command);
    Room update (int idRoom, CreateRoomCommand command);
    Room updateAvailability(int idRoom, boolean available);
    Room updateType(int idRoom, int idType);
    void delete(int idRoom);

}

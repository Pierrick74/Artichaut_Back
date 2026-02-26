package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.Room;
import java.util.List;

public interface RoomQueryUseCase {
    Room getById(int id);

    List<Room> getByRoomType (int typeId);
    List<Room> getAll();

    boolean isAvailable(int id);

    List<Room> getByNumber(int roomNumber);
}

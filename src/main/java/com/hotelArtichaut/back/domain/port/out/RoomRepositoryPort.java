package com.hotelArtichaut.back.domain.port.out;

import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.CreateRoomCommand;

import java.util.List;
import java.util.Optional;

public interface RoomRepositoryPort {
    Room create(CreateRoomCommand command);
    Room update(int idRoom, CreateRoomCommand command);
    Room updateAvailability(int idRoom, boolean available);
    Room updateType(int idRoom, int idType);
    Optional<Room> findById(int idRoom);
    List<Room> findAll();
    Optional<Room> findByNumber(int roomNumber);
    List<Room> findAvailableByType(int idType);
    void delete(int idRoom);
}
package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.CreateRoomCommand;

import java.util.List;
import java.util.Optional;

public interface RoomJpaRepository {
    Room create(CreateRoomCommand command);
    Room update(int idRoom, CreateRoomCommand command);
    Optional<Room> findById(int idRoom);
    List<Room> findAll();
    Optional<Room> findByNumber(int roomNumber);
    void delete(int idRoom);
}
package com.hotelArtichaut.back.domain.port.out;

import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.CreateRoomTypeCommand;

import java.util.List;
import java.util.Optional;

public interface RoomTypeRepositoryPort {
    RoomType create(CreateRoomTypeCommand command);
    RoomType update(int idType, CreateRoomTypeCommand command);
    void delete(int idType);
    Optional<RoomType> findById(int idType);
    Optional<RoomType> findByName(String typeName);
    List<RoomType> findAll();
}
package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.CreateRoomTypeCommand;
import java.util.List;
import java.util.Optional;

public interface RoomTypeJpaRepository {

    RoomType create(CreateRoomTypeCommand command);

    RoomType update(int idType, CreateRoomTypeCommand command);

    void delete(int idType);

    Optional<RoomType> findById(int idType);

    List<RoomType> findAll();
}


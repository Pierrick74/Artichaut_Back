package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.RoomType;

import java.util.List;

public interface RoomTypeQueryUseCase {
    RoomType getById(int idType);
    List<RoomType> getAll();
}
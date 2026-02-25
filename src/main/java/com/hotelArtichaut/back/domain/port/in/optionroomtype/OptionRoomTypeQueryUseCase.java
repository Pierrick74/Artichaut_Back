package com.hotelArtichaut.back.domain.port.in.optionroomtype;

import com.hotelArtichaut.back.domain.model.OptionRoomType;

import java.util.List;

public interface OptionRoomTypeQueryUseCase {
    OptionRoomType getById(int id);
    List<OptionRoomType> getByRoomType(int idType);
    List<OptionRoomType> getByOption(int idOption);
    List<OptionRoomType> getAll();
}
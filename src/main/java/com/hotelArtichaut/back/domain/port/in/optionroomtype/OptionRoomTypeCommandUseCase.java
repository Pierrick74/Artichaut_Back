package com.hotelArtichaut.back.domain.port.in.optionroomtype;

import com.hotelArtichaut.back.domain.model.OptionRoomType;

public interface OptionRoomTypeCommandUseCase {
    OptionRoomType create(int idType, int idOption);
    void delete(int id);
}
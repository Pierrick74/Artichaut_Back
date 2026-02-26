package com.hotelArtichaut.back.domain.port.out;

import com.hotelArtichaut.back.domain.model.OptionRoomType;

import java.util.List;
import java.util.Optional;

public interface OptionRoomTypeRepositoryPort {
    OptionRoomType save(OptionRoomType optionRoomType);
    Optional<OptionRoomType> findById(int id);
    Optional<OptionRoomType> findByIdTypeAndIdOption(int idType, int idOption);
    List<OptionRoomType> findByIdType(int idType);
    List<OptionRoomType> findByIdOption(int idOption);
    List<OptionRoomType> findAll();
    void deleteById(int id);
}
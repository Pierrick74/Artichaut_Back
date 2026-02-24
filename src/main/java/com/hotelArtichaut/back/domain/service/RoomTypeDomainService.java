package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.RoomTypeJpaAdapter;
import com.hotelArtichaut.back.domain.exception.RoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.*;

import java.util.List;

public class RoomTypeDomainService implements RoomTypeCommandUseCase, RoomTypeQueryUseCase {

    private final RoomTypeJpaAdapter roomTypeJpaAdapter;

    public RoomTypeDomainService(RoomTypeJpaAdapter roomTypeJpaAdapter) {
        this.roomTypeJpaAdapter = roomTypeJpaAdapter;
    }


    @Override
    public RoomType create(CreateRoomTypeCommand command) {
        return roomTypeJpaAdapter.create(command);
    }

    @Override
    public RoomType update(int idType, CreateRoomTypeCommand command) {
        RoomType existing = roomTypeJpaAdapter.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        return roomTypeJpaAdapter.update(idType, command);
    }

    @Override
    public void delete(int idType) {
        RoomType existing = roomTypeJpaAdapter.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        roomTypeJpaAdapter.delete(idType);
    }


    @Override
    public RoomType getById(int idType) {
        return roomTypeJpaAdapter.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
    }

    @Override
    public List<RoomType> getAll() {
        return roomTypeJpaAdapter.findAll();
    }
}
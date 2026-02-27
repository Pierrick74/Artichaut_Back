package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.exception.RoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.*;
import com.hotelArtichaut.back.domain.port.out.RoomTypeRepositoryPort;

import java.util.List;

public class RoomTypeDomainService implements RoomTypeCommandUseCase, RoomTypeQueryUseCase {

    private final RoomTypeRepositoryPort roomTypeRepositoryPort;

    public RoomTypeDomainService(RoomTypeRepositoryPort roomTypeRepositoryPort) {
        this.roomTypeRepositoryPort = roomTypeRepositoryPort;
    }

    @Override
    public RoomType create(CreateRoomTypeCommand command) {
        if (roomTypeRepositoryPort.findByName(command.getTypeName()).isPresent()) {
            throw new IllegalArgumentException("Room type already exists: " + command.getTypeName());
        }
        return roomTypeRepositoryPort.create(command);
    }

    @Override
    public RoomType update(int idType, CreateRoomTypeCommand command) {
        roomTypeRepositoryPort.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        return roomTypeRepositoryPort.update(idType, command);
    }

    @Override
    public void delete(int idType) {
        roomTypeRepositoryPort.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        roomTypeRepositoryPort.delete(idType);
    }

    @Override
    public RoomType getById(int idType) {
        return roomTypeRepositoryPort.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
    }

    @Override
    public RoomType getByName(String typeName) {
        return roomTypeRepositoryPort.findByName(typeName)
                .orElseThrow(() -> new RoomTypeNotFoundException(typeName));
    }

    @Override
    public List<RoomType> getAll() {
        return roomTypeRepositoryPort.findAll();
    }
}
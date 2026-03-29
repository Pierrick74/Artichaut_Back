package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.exception.RoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.Option;
import com.hotelArtichaut.back.domain.model.OptionRoomType;
import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.*;
import com.hotelArtichaut.back.domain.port.out.OptionRoomTypeRepositoryPort;
import com.hotelArtichaut.back.domain.port.out.RoomTypeRepositoryPort;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionJpaRepository;

import java.util.List;

public class RoomTypeDomainService implements RoomTypeCommandUseCase, RoomTypeQueryUseCase {

    private final RoomTypeRepositoryPort roomTypeRepositoryPort;
    private final OptionRoomTypeRepositoryPort optionRoomTypeRepositoryPort;
    private final OptionJpaRepository optionJpaRepository;

    public RoomTypeDomainService(RoomTypeRepositoryPort roomTypeRepositoryPort,
                                 OptionRoomTypeRepositoryPort optionRoomTypeRepositoryPort,
                                 OptionJpaRepository optionJpaRepository) {
        this.roomTypeRepositoryPort = roomTypeRepositoryPort;
        this.optionRoomTypeRepositoryPort = optionRoomTypeRepositoryPort;
        this.optionJpaRepository = optionJpaRepository;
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
        RoomType roomType = roomTypeRepositoryPort.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        return enrichWithOptions(roomType);
    }

    @Override
    public RoomType getByName(String typeName) {
        RoomType roomType = roomTypeRepositoryPort.findByName(typeName)
                .orElseThrow(() -> new RoomTypeNotFoundException(typeName));
        return enrichWithOptions(roomType);
    }

    @Override
    public List<RoomType> getAll() {
        return roomTypeRepositoryPort.findAll().stream()
                .map(this::enrichWithOptions)
                .toList();
    }

    private RoomType enrichWithOptions(RoomType roomType) {
        List<Option> options = optionRoomTypeRepositoryPort.findByIdType(roomType.getIdType()).stream()
                .map(OptionRoomType::getIdOption)
                .map(optionJpaRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .toList();
        roomType.setOptions(options);
        return roomType;
    }
}
package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomJpaRepository;
import com.hotelArtichaut.back.domain.exception.RoomNotFoundException;
import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.*;

import java.util.List;

public class RoomDomainService implements RoomCommandUseCase, RoomQueryUseCase {

    private final RoomJpaRepository roomJpaRepository;
    private final RoomTypeQueryUseCase roomTypeQueryUseCase;

    public RoomDomainService(RoomJpaRepository roomJpaRepository, RoomTypeQueryUseCase roomTypeQueryUseCase) {
        this.roomJpaRepository = roomJpaRepository;
        this.roomTypeQueryUseCase = roomTypeQueryUseCase;
    }

    @Override
    public Room create(CreateRoomCommand command) {
        return roomJpaRepository.create(command);
    }

    @Override
    public Room update(int idRoom, CreateRoomCommand command) {
        roomJpaRepository.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        return roomJpaRepository.update(idRoom, command);
    }

    @Override
    public void delete(int idRoom) {
        roomJpaRepository.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        roomJpaRepository.delete(idRoom);
    }



    @Override
    public Room getById(int idRoom) {
        return roomJpaRepository.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
    }

    @Override
    public List<Room> getAll() {
        return roomJpaRepository.findAll();
    }

    @Override
    public List<Room> getByNumber(int roomNumber) {
        return roomJpaRepository.findByNumber(roomNumber)
                .map(List::of)
                .orElse(List.of());
    }

    @Override
    public boolean isAvailable(int idRoom) {
        return roomJpaRepository.findById(idRoom)
                .map(Room::isAvailable)
                .orElse(false);
    }

    @Override
    public List<Room> getByRoomType(int typeId) {
        return roomJpaRepository.findAll().stream()
                .filter(room -> room.getIdType() == typeId)
                .toList();
    }
}
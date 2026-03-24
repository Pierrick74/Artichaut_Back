package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.exception.RoomAlreadyExistsException;
import com.hotelArtichaut.back.domain.exception.RoomNotFoundException;
import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.*;
import com.hotelArtichaut.back.domain.port.out.RoomRepositoryPort;

import java.util.List;

public class RoomDomainService implements RoomCommandUseCase, RoomQueryUseCase {

    private final RoomRepositoryPort roomRepositoryPort;

    public RoomDomainService(RoomRepositoryPort roomRepositoryPort) {
        this.roomRepositoryPort = roomRepositoryPort;
    }

    @Override
    public Room create(CreateRoomCommand command) {
        roomRepositoryPort.findByNumber(command.getRoomNumber())
                .ifPresent(r -> { throw new RoomAlreadyExistsException(command.getRoomNumber()); });
        return roomRepositoryPort.create(command);
    }

    @Override
    public Room update(int idRoom, CreateRoomCommand command) {
        roomRepositoryPort.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        return roomRepositoryPort.update(idRoom, command);
    }

    @Override
    public Room updateAvailability(int idRoom, boolean available) {
        roomRepositoryPort.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        return roomRepositoryPort.updateAvailability(idRoom, available);
    }

    @Override
    public Room updateType(int idRoom, int idType) {
        roomRepositoryPort.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        return roomRepositoryPort.updateType(idRoom, idType);
    }

    @Override
    public void delete(int idRoom) {
        roomRepositoryPort.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        roomRepositoryPort.delete(idRoom);
    }

    @Override
    public Room getById(int idRoom) {
        return roomRepositoryPort.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
    }

    @Override
    public List<Room> getAll() {
        return roomRepositoryPort.findAll();
    }

    @Override
    public List<Room> getByNumber(int roomNumber) {
        return roomRepositoryPort.findByNumber(roomNumber)
                .map(List::of)
                .orElse(List.of());
    }

    @Override
    public boolean isAvailable(int idRoom) {
        return roomRepositoryPort.findById(idRoom)
                .map(Room::isAvailable)
                .orElse(false);
    }

    @Override
    public List<Room> getByRoomType(int typeId) {
        return roomRepositoryPort.findAll().stream()
                .filter(room -> room.getRoomType().getIdType() == typeId)
                .toList();
    }
}
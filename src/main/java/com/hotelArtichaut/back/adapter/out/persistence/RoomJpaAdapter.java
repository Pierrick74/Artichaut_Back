package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomTypeSpringDataRepository;
import com.hotelArtichaut.back.domain.exception.RoomNotFoundException;
import com.hotelArtichaut.back.domain.exception.RoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.CreateRoomCommand;
import com.hotelArtichaut.back.domain.port.out.RoomRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RoomJpaAdapter implements RoomRepositoryPort {

    private final RoomSpringDataRepository roomSpringDataRepository;
    private final RoomTypeSpringDataRepository roomTypeSpringDataRepository;

    @Override
    public Room create(CreateRoomCommand command) {
        // Verifica que o tipo de quarto existe antes de criar
        roomTypeSpringDataRepository.findById(command.getIdType())
                .orElseThrow(() -> new RoomTypeNotFoundException(command.getIdType()));

        RoomJpaEntity entity = new RoomJpaEntity();
        entity.setRoomNumber(command.getRoomNumber());
        entity.setIdType(command.getIdType());
        entity.setAvailable(command.isAvailable());

        return toDomain(roomSpringDataRepository.save(entity));
    }

    @Override
    public Room update(int idRoom, CreateRoomCommand command) {
        RoomJpaEntity entity = roomSpringDataRepository.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));

        // Verifica que o novo tipo existe
        roomTypeSpringDataRepository.findById(command.getIdType())
                .orElseThrow(() -> new RoomTypeNotFoundException(command.getIdType()));

        entity.setRoomNumber(command.getRoomNumber());
        entity.setIdType(command.getIdType());
        entity.setAvailable(command.isAvailable());

        return toDomain(roomSpringDataRepository.save(entity));
    }

    @Override
    public Optional<Room> findById(int idRoom) {
        return roomSpringDataRepository.findById(idRoom).map(this::toDomain);
    }

    @Override
    public List<Room> findAll() {
        return roomSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Room> findByNumber(int roomNumber) {
        return roomSpringDataRepository.findByRoomNumber(roomNumber).stream()
                .findFirst()
                .map(this::toDomain);
    }

    @Override
    public List<Room> findAvailableByType(int idType) {
        return roomSpringDataRepository.findByIdTypeAndIsAvailableTrue(idType).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Room updateAvailability(int idRoom, boolean available) {
        RoomJpaEntity entity = roomSpringDataRepository.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        entity.setAvailable(available);
        return toDomain(roomSpringDataRepository.save(entity));
    }

    @Override
    public Room updateType(int idRoom, int idType) {
        RoomJpaEntity entity = roomSpringDataRepository.findById(idRoom)
                .orElseThrow(() -> new RoomNotFoundException(idRoom));
        roomTypeSpringDataRepository.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        entity.setIdType(idType);
        return toDomain(roomSpringDataRepository.save(entity));
    }

    @Override
    public void delete(int idRoom) {
        roomSpringDataRepository.deleteById(idRoom);
    }

    private Room toDomain(RoomJpaEntity entity) {
        RoomTypeJpaEntity roomTypeEntity = roomTypeSpringDataRepository.findById(entity.getIdType())
                .orElseThrow(() -> new RoomTypeNotFoundException(entity.getIdType()));

        RoomType roomType = new RoomType(
                roomTypeEntity.getIdType(),
                roomTypeEntity.getTypeName(),
                roomTypeEntity.getPriceRoom(),
                roomTypeEntity.getCapacityRoom(),
                roomTypeEntity.getSizeRoom()
        );

        return new Room(
                entity.getIdRoom(),
                entity.getRoomNumber(),
                entity.isAvailable(),
                roomType
        );
    }
}
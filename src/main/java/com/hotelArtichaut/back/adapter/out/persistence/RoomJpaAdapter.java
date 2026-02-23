package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.CreateRoomCommand;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RoomJpaAdapter implements RoomJpaRepository {

    private final RoomSpringDataRepository roomSpringDataRepository;

    @Override
    public Room create(CreateRoomCommand command) {

        RoomJpaEntity entity = RoomJpaEntity.builder()
                .roomNumber(command.getRoomNumber())
                .idType(command.getIdType())
                .isAvailable(true)
                .build();

        RoomJpaEntity saved = roomSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Room update(int idRoom, CreateRoomCommand command) {
        RoomJpaEntity entity = roomSpringDataRepository.findById(idRoom)
                .orElseThrow(() -> new RuntimeException("Room with id: " + idRoom + "not found"));

        entity.setRoomNumber(command.getRoomNumber());
        entity.setIdType(command.getIdType());


        RoomJpaEntity saved = roomSpringDataRepository.save(entity);
        return toDomain(saved);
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
    public void delete(int idRoom) {
        roomSpringDataRepository.deleteById(idRoom);
    }


    private Room toDomain(RoomJpaEntity entity) {
        return new Room(
                entity.getIdRoom(),
                entity.getRoomNumber(),
                entity.getIdType(),
                entity.isAvailable()
        );
    }
}
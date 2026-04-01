package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomTypeSpringDataRepository;
import com.hotelArtichaut.back.domain.exception.RoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.RoomType;
import com.hotelArtichaut.back.domain.port.in.CreateRoomTypeCommand;
import com.hotelArtichaut.back.domain.port.out.RoomTypeRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RoomTypeJpaAdapter implements RoomTypeRepositoryPort {

    private final RoomTypeSpringDataRepository repository;

    @Override
    public RoomType create(CreateRoomTypeCommand command) {
        RoomTypeJpaEntity entity = RoomTypeJpaEntity.builder()
                .typeName(command.getTypeName())
                .priceRoom(command.getPriceRoom())
                .capacityRoom(command.getCapacityRoom())
                .sizeRoom(command.getSizeRoom())
                .imageUrl(command.getImageUrl())
                .build();
        return toDomain(repository.save(entity));
    }

    @Override
    public RoomType update(int idType, CreateRoomTypeCommand command) {
        RoomTypeJpaEntity entity = repository.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        entity.setTypeName(command.getTypeName());
        entity.setPriceRoom(command.getPriceRoom());
        entity.setCapacityRoom(command.getCapacityRoom());
        entity.setSizeRoom(command.getSizeRoom());
        entity.setImageUrl(command.getImageUrl());
        return toDomain(repository.save(entity));
    }

    @Override
    public void delete(int idType) {
        if (!repository.existsById(idType)) {
            throw new RoomTypeNotFoundException(idType);
        }
        repository.deleteById(idType);
    }

    @Override
    public Optional<RoomType> findById(int idType) {
        return repository.findById(idType).map(this::toDomain);
    }

    @Override
    public Optional<RoomType> findByName(String typeName) {
        return repository.findByTypeNameIgnoreCase(typeName).map(this::toDomain);
    }

    @Override
    public List<RoomType> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private RoomType toDomain(RoomTypeJpaEntity entity) {
        return RoomType.builder()
                .idType(entity.getIdType())
                .typeName(entity.getTypeName())
                .priceRoom(entity.getPriceRoom())
                .capacityRoom(entity.getCapacityRoom())
                .sizeRoom(entity.getSizeRoom())
                .imageUrl(entity.getImageUrl())
                .build();
    }
}
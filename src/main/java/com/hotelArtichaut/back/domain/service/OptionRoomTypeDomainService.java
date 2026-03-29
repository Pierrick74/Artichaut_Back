package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.exception.OptionNotFoundException;
import com.hotelArtichaut.back.domain.exception.OptionRoomTypeAlreadyExistsException;
import com.hotelArtichaut.back.domain.exception.OptionRoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.exception.RoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.OptionRoomType;
import com.hotelArtichaut.back.domain.port.in.optionroomtype.OptionRoomTypeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.optionroomtype.OptionRoomTypeQueryUseCase;
import com.hotelArtichaut.back.domain.port.out.OptionRoomTypeRepositoryPort;
import com.hotelArtichaut.back.domain.port.out.RoomTypeRepositoryPort;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionJpaRepository;

import java.util.List;

public class OptionRoomTypeDomainService implements OptionRoomTypeCommandUseCase, OptionRoomTypeQueryUseCase {

    private final OptionRoomTypeRepositoryPort optionRoomTypeRepositoryPort;
    private final RoomTypeRepositoryPort roomTypeRepositoryPort;
    private final OptionJpaRepository optionJpaRepository;

    public OptionRoomTypeDomainService(OptionRoomTypeRepositoryPort optionRoomTypeRepositoryPort,
                                       RoomTypeRepositoryPort roomTypeRepositoryPort,
                                       OptionJpaRepository optionJpaRepository) {
        this.optionRoomTypeRepositoryPort = optionRoomTypeRepositoryPort;
        this.roomTypeRepositoryPort = roomTypeRepositoryPort;
        this.optionJpaRepository = optionJpaRepository;
    }

    @Override
    public OptionRoomType create(int idType, int idOption) {
        roomTypeRepositoryPort.findById(idType)
                .orElseThrow(() -> new RoomTypeNotFoundException(idType));
        optionJpaRepository.findById(idOption)
                .orElseThrow(() -> new OptionNotFoundException(idOption));

        optionRoomTypeRepositoryPort.findByIdTypeAndIdOption(idType, idOption)
                .ifPresent(e -> { throw new OptionRoomTypeAlreadyExistsException(idType, idOption); });

        OptionRoomType optionRoomType = OptionRoomType.builder()
                .idType(idType)
                .idOption(idOption)
                .build();
        return optionRoomTypeRepositoryPort.save(optionRoomType);
    }

    @Override
    public void delete(int id) {
        optionRoomTypeRepositoryPort.findById(id)
                .orElseThrow(() -> new OptionRoomTypeNotFoundException(id));
        optionRoomTypeRepositoryPort.deleteById(id);
    }

    @Override
    public OptionRoomType getById(int id) {
        return optionRoomTypeRepositoryPort.findById(id)
                .orElseThrow(() -> new OptionRoomTypeNotFoundException(id));
    }

    @Override
    public List<OptionRoomType> getByRoomType(int idType) {
        return optionRoomTypeRepositoryPort.findByIdType(idType);
    }

    @Override
    public List<OptionRoomType> getByOption(int idOption) {
        return optionRoomTypeRepositoryPort.findByIdOption(idOption);
    }

    @Override
    public List<OptionRoomType> getAll() {
        return optionRoomTypeRepositoryPort.findAll();
    }
}
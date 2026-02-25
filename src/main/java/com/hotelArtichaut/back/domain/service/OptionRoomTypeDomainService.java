package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.exception.OptionRoomTypeAlreadyExistsException;
import com.hotelArtichaut.back.domain.exception.OptionRoomTypeNotFoundException;
import com.hotelArtichaut.back.domain.model.OptionRoomType;
import com.hotelArtichaut.back.domain.port.in.optionroomtype.OptionRoomTypeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.optionroomtype.OptionRoomTypeQueryUseCase;
import com.hotelArtichaut.back.domain.port.out.OptionRoomTypeRepositoryPort;

import java.util.List;

public class OptionRoomTypeDomainService implements OptionRoomTypeCommandUseCase, OptionRoomTypeQueryUseCase {

    private final OptionRoomTypeRepositoryPort optionRoomTypeRepositoryPort;

    public OptionRoomTypeDomainService(OptionRoomTypeRepositoryPort optionRoomTypeRepositoryPort) {
        this.optionRoomTypeRepositoryPort = optionRoomTypeRepositoryPort;
    }

    @Override
    public OptionRoomType create(int idType, int idOption) {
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
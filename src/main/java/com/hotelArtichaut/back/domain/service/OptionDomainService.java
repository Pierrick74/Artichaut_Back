package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.OptionJpaRepository;
import com.hotelArtichaut.back.domain.exception.OptionNotFoundException;
import com.hotelArtichaut.back.domain.model.Option;
import com.hotelArtichaut.back.domain.port.in.CreateOptionCommand;
import com.hotelArtichaut.back.domain.port.in.OptionCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.OptionQueryUseCase;

import java.util.List;

public class OptionDomainService implements OptionCommandUseCase, OptionQueryUseCase {

    private final OptionJpaRepository optionJpaRepository;

    public OptionDomainService(OptionJpaRepository optionJpaRepository) {
        this.optionJpaRepository = optionJpaRepository;
    }

    @Override
    public Option create(CreateOptionCommand command) {
        return optionJpaRepository.create(command);
    }

    @Override
    public Option update(int id, CreateOptionCommand command) {
        optionJpaRepository.findById(id)
                .orElseThrow(() -> new OptionNotFoundException(id));
        return optionJpaRepository.update(id, command);
    }

    @Override
    public void delete(int id) {
        optionJpaRepository.findById(id)
                .orElseThrow(() -> new OptionNotFoundException(id));
        optionJpaRepository.deleteById(id);
    }

    @Override
    public Option getById(int id) {
        return optionJpaRepository.findById(id)
                .orElseThrow(() -> new OptionNotFoundException(id));
    }

    @Override
    public List<Option> getByName(String name) {
        return optionJpaRepository.findAll().stream()
                .filter(o -> o.getNameOption().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    @Override
    public List<Option> getAll() {
        return optionJpaRepository.findAll();
    }
}
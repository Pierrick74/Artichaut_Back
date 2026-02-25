package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionJpaRepository;
import com.hotelArtichaut.back.domain.exception.OptionNotFoundException;
import com.hotelArtichaut.back.domain.model.Option;
import com.hotelArtichaut.back.domain.port.in.option.OptionCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.option.OptionQueryUseCase;

import java.util.List;

public class OptionDomainService implements OptionCommandUseCase, OptionQueryUseCase {

    private final OptionJpaRepository optionJpaRepository;

    public OptionDomainService(OptionJpaRepository optionJpaRepository) {
        this.optionJpaRepository = optionJpaRepository;
    }

    @Override
    public Option create(Option option) {
        return optionJpaRepository.save(option);
    }

    @Override
    public Option update(int id, Option option) {
        optionJpaRepository.findById(id)
                .orElseThrow(() -> new OptionNotFoundException(id));
        option.setId(id);
        return optionJpaRepository.save(option);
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
        List<Option> result = optionJpaRepository.findAll().stream()
                .filter(o -> o.getNameOption().toLowerCase().contains(name.toLowerCase()))
                .toList();
        if (result.isEmpty()) {
            throw new OptionNotFoundException(name);
        }
        return result;
    }

    @Override
    public List<Option> getAll() {
        return optionJpaRepository.findAll();
    }
}
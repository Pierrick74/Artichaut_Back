package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.domain.model.Option;
import com.hotelArtichaut.back.domain.port.in.CreateOptionCommand;

import java.util.List;
import java.util.Optional;

public interface OptionJpaRepository {
    Option create(CreateOptionCommand command);
    Option update(int id, CreateOptionCommand command);
    Option save(Option option);
    Optional<Option> findById(int id);
    Optional<Option> findByName(String name);
    List<Option> findAll();
    void deleteById(int id);
    void deleteByName(String name);
}
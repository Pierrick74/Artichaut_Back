package com.hotelArtichaut.back.adapter.out.persistence.repository.option;

import com.hotelArtichaut.back.domain.model.Option;

import java.util.List;
import java.util.Optional;

public interface OptionJpaRepository {
    Option save(Option option);
    Optional<Option> findById(int id);
    Optional<Option> findByName(String name);
    List<Option> findAll();
    void deleteById(int id);
    void deleteByName(String name);
}
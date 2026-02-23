package com.hotelArtichaut.back.domain.port.in.option;

import com.hotelArtichaut.back.domain.model.Option;

import java.util.List;

public interface OptionQueryUseCase {
    Option getById(int id);
    List<Option> getByName(String name);
    List<Option> getAll();
}
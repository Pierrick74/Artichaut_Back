package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.Option;

public interface OptionCommandUseCase {
    Option create(CreateOptionCommand command);
    Option update(int id, CreateOptionCommand command);
    void delete(int id);
}
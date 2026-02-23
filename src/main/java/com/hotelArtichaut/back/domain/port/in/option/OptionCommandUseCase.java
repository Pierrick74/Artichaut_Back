package com.hotelArtichaut.back.domain.port.in.option;

import com.hotelArtichaut.back.domain.model.Option;

public interface OptionCommandUseCase {
    Option create(Option option);
    Option update(int id, Option option);
    void delete(int id);
}
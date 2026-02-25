package com.hotelArtichaut.back.domain.port.in.promocode;

import com.hotelArtichaut.back.domain.model.Promocode;

import java.time.LocalDate;
import java.util.List;

public interface PromocodeQueryUseCase {
    Promocode getById(int id);
    Promocode getByName(String name);
    List<Promocode> getAll();
    boolean isValid(String name, LocalDate date);
}
package com.hotelArtichaut.back.domain.port.in.promocode;

import com.hotelArtichaut.back.domain.model.Promocode;

public interface PromocodeCommandUseCase {
    Promocode save(Promocode promocode);
    void deleteById(int id);
    Promocode update(int id, Promocode promocode);
}
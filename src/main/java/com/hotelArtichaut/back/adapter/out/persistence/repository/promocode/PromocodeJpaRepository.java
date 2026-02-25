package com.hotelArtichaut.back.adapter.out.persistence.repository.promocode;

import com.hotelArtichaut.back.domain.model.Promocode;

import java.util.List;
import java.util.Optional;

public interface PromocodeJpaRepository {

    Promocode save(Promocode promocode);
    Optional<Promocode> findById(int id);
    Optional<Promocode> findByName(String name);
    List<Promocode> findAll();
    void deleteById(int id);
}
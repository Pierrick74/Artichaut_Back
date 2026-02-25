package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeJpaRepository;
import com.hotelArtichaut.back.domain.exception.PromocodeNotFoundException;
import com.hotelArtichaut.back.domain.model.Promocode;
import com.hotelArtichaut.back.domain.port.in.promocode.PromocodeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.promocode.PromocodeQueryUseCase;

import java.time.LocalDate;
import java.util.List;

public class PromocodeDomainService implements PromocodeCommandUseCase, PromocodeQueryUseCase {

    private final PromocodeJpaRepository promocodeJpaRepository;

    public PromocodeDomainService(PromocodeJpaRepository promocodeJpaRepository) {
        this.promocodeJpaRepository = promocodeJpaRepository;
    }

    @Override
    public Promocode save(Promocode promocode) {
        if (promocode.getName() == null || promocode.getName().isBlank()) {
            throw new IllegalArgumentException("le promocode doit avoir un nom");
        }
        if (promocode.getReduction() < 0) {
            throw new IllegalArgumentException("Reduction negative");
        }
        if (promocode.getBeginDate() == null || promocode.getEndDate() == null
                || promocode.getBeginDate().isAfter(promocode.getEndDate())) {
            throw new IllegalArgumentException("les dates sont invalide");
        }
        return promocodeJpaRepository.save(promocode);
    }

    @Override
    public Promocode update(int id, Promocode promocode) {
        promocodeJpaRepository.findById(id)
                .orElseThrow(() -> new PromocodeNotFoundException(id));
        if (promocode.getName() == null || promocode.getName().isBlank()) {
            throw new IllegalArgumentException("le promocode doit avoir un nom");
        }
        if (promocode.getReduction() < 0) {
            throw new IllegalArgumentException("Reduction negative");
        }
        if (promocode.getBeginDate() == null || promocode.getEndDate() == null
                || promocode.getBeginDate().isAfter(promocode.getEndDate())) {
            throw new IllegalArgumentException("les dates sont invalide");
        }
        promocode.setId(id);
        return promocodeJpaRepository.save(promocode);
    }

    @Override
    public void deleteById(int id) {
        promocodeJpaRepository.findById(id)
                .orElseThrow(() -> new PromocodeNotFoundException(id));
        promocodeJpaRepository.deleteById(id);
    }

    @Override
    public Promocode getById(int id) {
        return promocodeJpaRepository.findById(id)
                .orElseThrow(() -> new PromocodeNotFoundException(id));
    }

    @Override
    public Promocode getByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("le promocode doit avoir un nom");
        }
        return promocodeJpaRepository.findByName(name)
                .orElseThrow(() -> new PromocodeNotFoundException(name));
    }

    @Override
    public List<Promocode> getAll() {
        return promocodeJpaRepository.findAll();
    }

    @Override
    public boolean isValid(String name, LocalDate date) {
        Promocode promocode = promocodeJpaRepository.findByName(name)
                .orElseThrow(() -> new PromocodeNotFoundException(name));
        return !date.isBefore(promocode.getBeginDate()) && !date.isAfter(promocode.getEndDate());
    }
}
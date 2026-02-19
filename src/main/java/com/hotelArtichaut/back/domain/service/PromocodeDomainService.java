package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.PromocodeJpaRepository;
import com.hotelArtichaut.back.domain.exception.BookingNotFoundException;
import com.hotelArtichaut.back.domain.exception.PromocodeNotFoundException;
import com.hotelArtichaut.back.domain.model.Promocode;
import com.hotelArtichaut.back.domain.port.in.PromocodeCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.PromocodeQueryUseCase;

import java.time.LocalDate;
import java.util.List;

public class PromocodeDomainService implements PromocodeCommandUseCase, PromocodeQueryUseCase {

    private final PromocodeJpaRepository promocodeJpaRepository;

    public PromocodeDomainService(PromocodeJpaRepository promocodeJpaRepository) {
        this.promocodeJpaRepository = promocodeJpaRepository;
    }

    @Override
    public Promocode save(Promocode promocode) {
        return promocodeJpaRepository.save(promocode);
    }

    @Override
    public Promocode update(int id, Promocode promocode) {
        promocodeJpaRepository.findById(id)
                .orElseThrow(() -> new PromocodeNotFoundException(id));
        return promocodeJpaRepository.update(id, promocode);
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
package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.PromocodeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.PromocodeJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.PromocodeSpringDataRepository;
import com.hotelArtichaut.back.domain.model.Promocode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PromocodeJpaAdapter implements PromocodeJpaRepository {

    private final PromocodeSpringDataRepository promocodeSpringDataRepository;

    @Override
    public Promocode save(Promocode promocode) {
        PromocodeJpaEntity entity = toEntity(promocode);
        PromocodeJpaEntity saved = promocodeSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Promocode update(int id, Promocode promocode) {
        PromocodeJpaEntity entity = promocodeSpringDataRepository.findById(id)
                .orElseThrow();
        entity.setName(promocode.getName());
        entity.setReduction(promocode.getReduction());
        entity.setBeginDate(promocode.getBeginDate());
        entity.setEndDate(promocode.getEndDate());
        PromocodeJpaEntity saved = promocodeSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Promocode> findById(int id) {
        return promocodeSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Promocode> findByName(String name) {
        return promocodeSpringDataRepository.findByName(name).map(this::toDomain);
    }

    @Override
    public List<Promocode> findAll() {
        return promocodeSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(int id) {
        promocodeSpringDataRepository.deleteById(id);
    }

    private PromocodeJpaEntity toEntity(Promocode promocode) {
        return new PromocodeJpaEntity(
                promocode.getId(),
                promocode.getName(),
                promocode.getReduction(),
                promocode.getBeginDate(),
                promocode.getEndDate()
        );
    }

    private Promocode toDomain(PromocodeJpaEntity entity) {
        return new Promocode(
                entity.getId(),
                entity.getName(),
                entity.getReduction(),
                entity.getBeginDate(),
                entity.getEndDate()
        );
    }
}
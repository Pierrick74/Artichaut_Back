package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionSpringDataRepository;
import com.hotelArtichaut.back.domain.model.Option;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OptionJpaAdapter implements OptionJpaRepository {

    private final OptionSpringDataRepository optionSpringDataRepository;

    @Override
    public Option save(Option option) {
        OptionJpaEntity entity = toEntity(option);
        OptionJpaEntity saved = optionSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Option> findById(int id) {
        return optionSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Option> findByName(String name) {
        return optionSpringDataRepository.findByNameOption(name).map(this::toDomain);
    }

    @Override
    public List<Option> findAll() {
        return optionSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(int id) {
        optionSpringDataRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByName(String name) {
        optionSpringDataRepository.deleteByNameOption(name);
    }

    private OptionJpaEntity toEntity(Option option) {
        return OptionJpaEntity.builder()
                .id(option.getId())
                .priceOption(option.getPriceOption())
                .nameOption(option.getNameOption())
                .priceMode(option.getPriceMode())
                .description(option.getDescription())
                .imageUrl(option.getImageUrl())
                .build();
    }

    private Option toDomain(OptionJpaEntity entity) {
        return new Option(
                entity.getId(),
                entity.getPriceOption(),
                entity.getNameOption(),
                entity.getPriceMode(),
                entity.getDescription(),
                entity.getImageUrl()
        );
    }
}
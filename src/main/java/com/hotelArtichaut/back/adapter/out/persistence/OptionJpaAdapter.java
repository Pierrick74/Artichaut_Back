package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.OptionJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.OptionSpringDataRepository;
import com.hotelArtichaut.back.domain.model.Option;
import com.hotelArtichaut.back.domain.port.in.CreateOptionCommand;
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
    public Option create(CreateOptionCommand command) {
        OptionJpaEntity entity = new OptionJpaEntity();
        entity.setPriceOption(command.getPriceOption());
        entity.setNameOption(command.getNameOption());
        entity.setPriceMode(command.getPriceMode());
        OptionJpaEntity saved = optionSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Option update(int id, CreateOptionCommand command) {
        OptionJpaEntity entity = optionSpringDataRepository.findById(id).orElseThrow();
        entity.setPriceOption(command.getPriceOption());
        entity.setNameOption(command.getNameOption());
        entity.setPriceMode(command.getPriceMode());
        OptionJpaEntity saved = optionSpringDataRepository.save(entity);
        return toDomain(saved);
    }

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
        return new OptionJpaEntity(
                option.getId(),
                option.getPriceOption(),
                option.getNameOption(),
                option.getPriceMode()
        );
    }

    private Option toDomain(OptionJpaEntity entity) {
        return new Option(
                entity.getId(),
                entity.getPriceOption(),
                entity.getNameOption(),
                entity.getPriceMode()
        );
    }
}
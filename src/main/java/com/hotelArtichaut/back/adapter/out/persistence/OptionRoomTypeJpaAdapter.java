package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionRoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.optionroomtype.OptionRoomTypeSpringDataRepository;
import com.hotelArtichaut.back.domain.model.OptionRoomType;
import com.hotelArtichaut.back.domain.port.out.OptionRoomTypeRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OptionRoomTypeJpaAdapter implements OptionRoomTypeRepositoryPort {

    private final OptionRoomTypeSpringDataRepository optionRoomTypeSpringDataRepository;

    @Override
    public OptionRoomType save(OptionRoomType optionRoomType) {
        OptionRoomTypeJpaEntity entity = toEntity(optionRoomType);
        return toDomain(optionRoomTypeSpringDataRepository.save(entity));
    }

    @Override
    public Optional<OptionRoomType> findById(int id) {
        return optionRoomTypeSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<OptionRoomType> findByIdTypeAndIdOption(int idType, int idOption) {
        return optionRoomTypeSpringDataRepository.findByIdTypeAndIdOption(idType, idOption).map(this::toDomain);
    }

    @Override
    public List<OptionRoomType> findByIdType(int idType) {
        return optionRoomTypeSpringDataRepository.findByIdType(idType).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<OptionRoomType> findByIdOption(int idOption) {
        return optionRoomTypeSpringDataRepository.findByIdOption(idOption).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<OptionRoomType> findAll() {
        return optionRoomTypeSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(int id) {
        optionRoomTypeSpringDataRepository.deleteById(id);
    }

    private OptionRoomTypeJpaEntity toEntity(OptionRoomType domain) {
        return OptionRoomTypeJpaEntity.builder()
                .id(domain.getId())
                .idType(domain.getIdType())
                .idOption(domain.getIdOption())
                .build();
    }

    private OptionRoomType toDomain(OptionRoomTypeJpaEntity entity) {
        return new OptionRoomType(
                entity.getId(),
                entity.getIdType(),
                entity.getIdOption()
        );
    }
}
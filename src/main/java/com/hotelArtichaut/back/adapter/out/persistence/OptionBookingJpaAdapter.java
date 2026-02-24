package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionBookingJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionSpringDataRepository;
import com.hotelArtichaut.back.domain.exception.BookingNotFoundException;
import com.hotelArtichaut.back.domain.exception.OptionNotFoundException;
import com.hotelArtichaut.back.domain.model.OptionBooking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OptionBookingJpaAdapter implements OptionBookingJpaRepository {

    private final OptionBookingSpringDataRepository optionBookingSpringDataRepository;
    private final BookingSpringDataRepository bookingSpringDataRepository;
    private final OptionSpringDataRepository optionSpringDataRepository;

    @Override
    public OptionBooking save(int bookingId, OptionBooking optionBooking) {
        BookingJpaEntity bookingEntity = bookingSpringDataRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        OptionJpaEntity optionEntity = optionSpringDataRepository.findByNameOption(optionBooking.getNameOption())
                .orElseThrow(() -> new OptionNotFoundException(optionBooking.getNameOption()));

        OptionBookingJpaEntity entity = new OptionBookingJpaEntity(
                0,
                bookingEntity,
                optionEntity,
                optionBooking.getOptionQuantity(),
                optionBooking.getAddedDate()
        );
        OptionBookingJpaEntity saved = optionBookingSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<OptionBooking> findById(int id) {
        return optionBookingSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<OptionBooking> findByBookingId(int bookingId) {
        return optionBookingSpringDataRepository.findByBookingId(bookingId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(int id) {
        optionBookingSpringDataRepository.deleteById(id);
    }

    private OptionBooking toDomain(OptionBookingJpaEntity entity) {
        OptionJpaEntity option = entity.getOption();
        return new OptionBooking(
                entity.getId(),
                option.getPriceOption(),
                option.getNameOption(),
                option.getPriceMode().name(),
                entity.getOptionQuantity(),
                entity.getAddedDate()
        );
    }
}
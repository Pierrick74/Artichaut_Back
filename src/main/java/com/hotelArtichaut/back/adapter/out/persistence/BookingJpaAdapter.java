package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.domain.exception.BookingAlreadyExistsException;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.port.in.CreateBookingCommand;
import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.PromocodeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.PromocodeSpringDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BookingJpaAdapter implements BookingJpaRepository {

    private final BookingSpringDataRepository bookingSpringDataRepository;
    private final PromocodeSpringDataRepository promocodeSpringDataRepository;

    @Override
    public Booking create(CreateBookingCommand command) {

        if (!isRoomIsAvailable(command)) {
            throw new BookingAlreadyExistsException(command.getRoomId());
        }
        BookingJpaEntity entity = new BookingJpaEntity();
        entity.setIdClient(command.getClientId());
        entity.setIdRoom(command.getRoomId());
        entity.setBeginDate(command.getBeginDate());
        entity.setEndDate(command.getEndDate());
        entity.setPersonCount(command.getPersonCount());
        entity.setPro(command.getIsPro());
        entity.setPaymentStatus(PaymentStatus.PENDING);
        BookingJpaEntity saved = bookingSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Booking update(int id, CreateBookingCommand command) {
        BookingJpaEntity entity = bookingSpringDataRepository.findById(id)
                .orElseThrow();
        entity.setIdClient(command.getClientId());
        entity.setIdRoom(command.getRoomId());
        entity.setBeginDate(command.getBeginDate());
        entity.setEndDate(command.getEndDate());
        entity.setPersonCount(command.getPersonCount());
        entity.setPro(command.getIsPro());
        BookingJpaEntity saved = bookingSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Booking> findById(int id) {
        return bookingSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Booking> findAll() {
        return bookingSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(int id) {
        bookingSpringDataRepository.deleteById(id);
    }

    @Override
    public Booking save(Booking booking) {
        BookingJpaEntity entity = toEntity(booking);
        BookingJpaEntity saved = bookingSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    private BookingJpaEntity toEntity(Booking booking) {
        PromocodeJpaEntity promocodeEntity = null;
        if (booking.getIdPromoCode() != 0) {
            promocodeEntity = promocodeSpringDataRepository.findById(booking.getIdPromoCode())
                    .orElse(null);
        }
        return new BookingJpaEntity(
                booking.getId(),
                booking.getIdClient(),
                booking.getIdRoom(),
                booking.getBeginDate(),
                booking.getEndDate(),
                booking.getPersonCount(),
                booking.getBookingPrice(),
                booking.isPayed(),
                booking.isPro(),
                promocodeEntity,
                booking.getPaymentStatus(),
                booking.getPayementToken()
        );
    }

    private Booking toDomain(BookingJpaEntity entity) {
        return new Booking(
                entity.getId(),
                entity.getIdClient(),
                entity.getIdRoom(),
                entity.getBeginDate(),
                entity.getEndDate(),
                entity.getPersonCount(),
                entity.getBookingPrice(),
                entity.isPayed(),
                entity.isPro(),
                entity.getPromocode() != null ? entity.getPromocode().getId() : 0,
                entity.getPromocode() != null ? entity.getPromocode().getName() : null,
                entity.getPaymentStatus(),
                entity.getPayementToken()
        );
    }

    private Boolean isRoomIsAvailable(CreateBookingCommand command) {
        List<BookingJpaEntity> conflicts = bookingSpringDataRepository
                .findByIdRoomAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
                        command.getRoomId(), command.getEndDate(), command.getBeginDate());

        if (!conflicts.isEmpty()) { return false; }

        //TODO check if room is available

        return true;
    }
}
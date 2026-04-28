package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.adapter.out.persistence.entity.BookingJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.PromocodeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BookingJpaAdapter implements BookingJpaRepository {

    private final BookingSpringDataRepository bookingSpringDataRepository;
    private final PromocodeSpringDataRepository promocodeSpringDataRepository;
    private final RoomSpringDataRepository roomSpringDataRepository;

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
    public List<Booking> findByIdClient(int idClient) {
        return bookingSpringDataRepository.findByIdClient(idClient).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsConflictForRoom(int idRoom, LocalDate beginDate, LocalDate endDate) {
        return bookingSpringDataRepository.existsByRoom_IdRoomAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
                idRoom, endDate, beginDate);
    }

    @Override
    public boolean existsConflictForClient(int idClient, LocalDate beginDate, LocalDate endDate) {
        return bookingSpringDataRepository.existsByIdClientAndBeginDateLessThanEqualAndEndDateGreaterThanEqual(
                idClient, endDate, beginDate);
    }

    @Override
    public List<Integer> findBookedRoomIdsByPeriod(LocalDate beginDate, LocalDate endDate) {
        return bookingSpringDataRepository.findBookedRoomIdsByPeriod(beginDate, endDate);
    }

    @Override
    public List<Booking> findActiveOnDate(LocalDate date) {
        return bookingSpringDataRepository.findActiveOnDate(date).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Booking save(Booking booking) {
        BookingJpaEntity entity = toEntity(booking);
        BookingJpaEntity saved = bookingSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    private BookingJpaEntity toEntity(Booking booking) {
        RoomJpaEntity roomEntity = roomSpringDataRepository.getReferenceById(booking.getIdRoom());
        PromocodeJpaEntity promocodeEntity = null;
        if (booking.getIdPromoCode() != 0) {
            promocodeEntity = promocodeSpringDataRepository.findById(booking.getIdPromoCode())
                    .orElse(null);
        }
        return new BookingJpaEntity(
                booking.getId(),
                booking.getIdClient(),
                roomEntity,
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
                entity.getRoom().getIdRoom(),
                null,
                entity.getBeginDate(),
                entity.getEndDate(),
                entity.getPersonCount(),
                entity.getBookingPrice(),
                entity.isPayed(),
                entity.isPro(),
                entity.getPromocode() != null ? entity.getPromocode().getId() : 0,
                entity.getPromocode() != null ? entity.getPromocode().getName() : null,
                entity.getPaymentStatus(),
                entity.getPayementToken(),
                null,
                new java.util.ArrayList<>()
        );
    }

}
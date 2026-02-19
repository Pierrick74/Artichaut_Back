package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.domain.exception.BookingNotFoundException;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.model.Promocode;
import com.hotelArtichaut.back.domain.port.in.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.BookingQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.CreateBookingCommand;
import com.hotelArtichaut.back.domain.port.in.PromocodeQueryUseCase;

import java.time.LocalDate;
import java.util.List;

public class BookingDomainService implements BookingCommandUseCase, BookingQueryUseCase {

    private final BookingJpaRepository bookingJpaRepository;
    private final PromocodeQueryUseCase promocodeQueryUseCase;

    public BookingDomainService(BookingJpaRepository bookingJpaRepository, PromocodeQueryUseCase promocodeQueryUseCase) {
        this.bookingJpaRepository = bookingJpaRepository;
        this.promocodeQueryUseCase = promocodeQueryUseCase;
    }

    @Override
    public Booking create(CreateBookingCommand command) {
        return bookingJpaRepository.create(command);
    }

    @Override
    public Booking update(int id, CreateBookingCommand command) {
        bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return bookingJpaRepository.update(id, command);
    }

    @Override
    public void cancel(int id) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setPaymentStatus(PaymentStatus.CANCELLED);
        bookingJpaRepository.save(booking);
    }

    @Override
    public void delete(int id) {
        bookingJpaRepository.deleteById(id);
    }

    @Override
    public Booking updatePayment(int id, PaymentStatus paymentStatus) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setPaymentStatus(paymentStatus);
        return bookingJpaRepository.save(booking);
    }

    @Override
    public Booking applyPromocode(int bookingId, String promocodeName) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        Promocode promocode = promocodeQueryUseCase.getByName(promocodeName);

        if (!promocodeQueryUseCase.isValid(promocodeName, LocalDate.now())) {
            throw new IllegalArgumentException("Promocode '" + promocodeName + "' is expired or not yet active");
        }

        booking.setIdPromoCode(promocode.getId());
        booking.setPromocodeName(promocode.getName());

        return bookingJpaRepository.save(booking);
    }

    @Override
    public Booking getById(int id) {
        return bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }

    @Override
    public List<Booking> getByClient(int clientId) {
        return bookingJpaRepository.findAll().stream()
                .filter(b -> b.getIdClient() == clientId)
                .toList();
    }

    @Override
    public List<Booking> getAll() {
        return bookingJpaRepository.findAll();
    }

    @Override
    public int getCalculatedPrice(int bookingId) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        int basePrice = booking.getBookingPrice();

        if (booking.getIdPromoCode() == 0) {
            return basePrice;
        }

        Promocode promocode = promocodeQueryUseCase.getById(booking.getIdPromoCode());
        return Math.round(basePrice * (1 - promocode.getReduction() / 100));
    }
}
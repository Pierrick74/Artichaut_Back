package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.port.in.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.BookingQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.CreateBookingCommand;
import com.hotelArtichaut.back.domain.exception.BookingNotFoundException;
import java.util.List;

public class BookingDomainService implements BookingCommandUseCase, BookingQueryUseCase {

    private final BookingJpaRepository bookingJpaRepository;

    public BookingDomainService(BookingJpaRepository bookingJpaRepository) {
        this.bookingJpaRepository = bookingJpaRepository;
    }

    @Override
    public Booking create(CreateBookingCommand command) {
        Booking booking = new Booking();
        booking.setIdClient(command.getClientId());
        booking.setIdRoom(command.getRoomId());
        booking.setBeginDate(command.getBeginDate());
        booking.setEndDate(command.getEndDate());
        booking.setPersonCount(command.getPersonCount());
        booking.setPro(command.getIsPro());
        booking.setPaymentStatus(PaymentStatus.PENDING);
        return bookingJpaRepository.save(booking);
    }

    @Override
    public Booking update(int id, CreateBookingCommand command) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setIdRoom(command.getRoomId());
        booking.setBeginDate(command.getBeginDate());
        booking.setEndDate(command.getEndDate());
        booking.setPersonCount(command.getPersonCount());
        booking.setPro(command.getIsPro());
        return bookingJpaRepository.save(booking);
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
        // TODO: logique de calcul du promocode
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
}

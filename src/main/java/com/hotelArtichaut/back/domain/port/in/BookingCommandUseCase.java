package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;

public interface BookingCommandUseCase {
    Booking create(CreateBookingCommand command);
    Booking update(int id, CreateBookingCommand command);
    void cancel(int id);
    void delete(int id);
    Booking updatePayment(int id, PaymentStatus paymentStatus);
    Booking applyPromocode(int bookingId, String promocodeName);
}
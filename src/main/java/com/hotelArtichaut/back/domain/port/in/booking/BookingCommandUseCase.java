package com.hotelArtichaut.back.domain.port.in.booking;

import com.hotelArtichaut.back.adapter.in.web.booking.FullBookingRequest;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.OptionBooking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;

public interface BookingCommandUseCase {
    Booking create(Booking booking);
    Booking createFullBooking(int userId, FullBookingRequest request);
    Booking update(int id, Booking booking);
    void cancel(int id);
    void delete(int id);
    Booking updatePayment(int id, PaymentStatus paymentStatus);
    Booking applyPromocode(int bookingId, String promocodeName);
    Booking addOption(int bookingId, OptionBooking optionBooking);
    Booking removeOption(int bookingId, int optionBookingId);
}
package com.hotelArtichaut.back.adapter.in.web;

import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.port.in.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.BookingQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingRestAdapter {

    private final BookingCommandUseCase bookingCommandUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;

    @PostMapping
    public ResponseEntity<BookingResponse> create(@RequestBody BookingRequest request) {
        Booking booking = new Booking(
                0,
                request.getClientId(),
                request.getRoomId(),
                request.getBeginDate(),
                request.getEndDate(),
                request.getPersonCount(),
                0,
                false,
                request.getIsPro(),
                0,
                request.getPromocodeName(),
                null,
                null
        );
        Booking created = bookingCommandUseCase.create(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> update(@PathVariable int id, @RequestBody BookingRequest request) {
        Booking booking = new Booking(
                0,
                request.getClientId(),
                request.getRoomId(),
                request.getBeginDate(),
                request.getEndDate(),
                request.getPersonCount(),
                0,
                false,
                request.getIsPro(),
                0,
                request.getPromocodeName(),
                null,
                null
        );
        Booking updated = bookingCommandUseCase.update(id, booking);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable int id) {
        bookingCommandUseCase.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        bookingCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/payment")
    public ResponseEntity<BookingResponse> updatePayment(@PathVariable int id, @RequestParam PaymentStatus status) {
        Booking booking = bookingCommandUseCase.updatePayment(id, status);
        return ResponseEntity.ok(toResponse(booking));
    }

    @PatchMapping("/{id}/promocode")
    public ResponseEntity<BookingResponse> applyPromocode(@PathVariable int id, @RequestParam String promocodeName) {
        Booking booking = bookingCommandUseCase.applyPromocode(id, promocodeName);
        return ResponseEntity.ok(toResponse(booking));
    }

    @GetMapping("/{id}/price")
    public ResponseEntity<Map<String, Integer>> getCalculatedPrice(@PathVariable int id) {
        int price = bookingQueryUseCase.getCalculatedPrice(id);
        return ResponseEntity.ok(Map.of("price", price));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getById(@PathVariable int id) {
        Booking booking = bookingQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(booking));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<BookingResponse>> getByClient(@PathVariable int clientId) {
        List<BookingResponse> responses = bookingQueryUseCase.getByClient(clientId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAll() {
        List<BookingResponse> responses = bookingQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getIdClient(),
                booking.getIdRoom(),
                booking.getBeginDate(),
                booking.getEndDate(),
                booking.getPersonCount(),
                booking.getBookingPrice(),
                booking.getPaymentStatus() != null ? booking.getPaymentStatus().name() : null,
                booking.getPromocodeName()
        );
    }
}
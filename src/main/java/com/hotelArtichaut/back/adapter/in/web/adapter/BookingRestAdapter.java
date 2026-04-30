package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.booking.BookingRequest;
import com.hotelArtichaut.back.adapter.in.web.booking.BookingResponse;
import com.hotelArtichaut.back.adapter.in.web.booking.FullBookingRequest;
import com.hotelArtichaut.back.adapter.in.web.booking.RoomTypeAvailabilityResponse;
import com.hotelArtichaut.back.adapter.in.web.option.OptionBookingRequest;
import com.hotelArtichaut.back.adapter.in.web.option.OptionBookingResponse;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.OptionBooking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.model.RoomTypeAvailability;
import com.hotelArtichaut.back.domain.port.in.booking.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.booking.BookingQueryUseCase;
import com.hotelArtichaut.back.infrastructure.security.UserDetailsAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingRestAdapter {

    private final BookingCommandUseCase bookingCommandUseCase;
    private final BookingQueryUseCase bookingQueryUseCase;

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAll() {
        List<BookingResponse> responses = bookingQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(@RequestBody BookingRequest request) {
        Booking booking = toBooking(request);
        Booking created = bookingCommandUseCase.create(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PostMapping("/full")
    public ResponseEntity<BookingResponse> createFullBooking(
            @AuthenticationPrincipal UserDetailsAdapter userDetails,
            @RequestBody FullBookingRequest request) {
        int userId = userDetails.getUser().getIdUser();
        Booking created = bookingCommandUseCase.createFullBooking(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getById(@PathVariable int id) {
        Booking booking = bookingQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(booking));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> update(@PathVariable int id, @RequestBody BookingRequest request) {
        Booking booking = toBooking(request);
        Booking updated = bookingCommandUseCase.update(id, booking);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable int id) {
        bookingCommandUseCase.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        bookingCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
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

    @GetMapping("/availability")
    public ResponseEntity<List<RoomTypeAvailabilityResponse>> getAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beginDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<RoomTypeAvailabilityResponse> responses = bookingQueryUseCase
                .getAvailabilityByPeriod(beginDate, endDate).stream()
                .map(a -> new RoomTypeAvailabilityResponse(a.getRoomType(), a.getTotalRooms(), a.getAvailableRooms()))
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<BookingResponse>> getByClient(@PathVariable int clientId) {
        List<BookingResponse> responses = bookingQueryUseCase.getByClient(clientId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping("/by-date")
    public ResponseEntity<List<BookingResponse>> getByDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<BookingResponse> responses = bookingQueryUseCase.getActiveOnDate(date).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{id}/options")
    public ResponseEntity<BookingResponse> addOption(@PathVariable int id, @RequestBody OptionBookingRequest request) {
        OptionBooking optionBooking = new OptionBooking(null, null, request.getOptionName(), null, request.getOptionQuantity(), null);
        Booking booking = bookingCommandUseCase.addOption(id, optionBooking);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(booking));
    }

    @DeleteMapping("/{id}/options/{optionBookingId}")
    public ResponseEntity<BookingResponse> removeOption(@PathVariable int id, @PathVariable int optionBookingId) {
        Booking booking = bookingCommandUseCase.removeOption(id, optionBookingId);
        return ResponseEntity.ok(toResponse(booking));
    }

    private Booking toBooking(BookingRequest request) {
        List<OptionBooking> options = request.getOptionBookings() != null
                ? request.getOptionBookings().stream()
                    .map(o -> new OptionBooking(null, null, o.getOptionName(), null, o.getOptionQuantity(), null))
                    .toList()
                : new ArrayList<>();
        return new Booking(
                0,
                request.getClientId(),
                0,
                request.getRoomType(),
                request.getBeginDate(),
                request.getEndDate(),
                request.getPersonCount(),
                0,
                false,
                request.getIsPro(),
                0,
                request.getPromocodeName(),
                null,
                null,
                null,
                options
        );
    }

    private OptionBookingResponse toOptionResponse(OptionBooking optionBooking) {
        return new OptionBookingResponse(
                optionBooking.getId(),
                optionBooking.getPriceOption(),
                optionBooking.getNameOption(),
                optionBooking.getPriceMode().name(),
                optionBooking.getOptionQuantity(),
                optionBooking.getAddedDate()
        );
    }

    private BookingResponse toResponse(Booking booking) {
        List<OptionBookingResponse> optionResponses = booking.getOptionBookings() != null
                ? booking.getOptionBookings().stream().map(this::toOptionResponse).toList()
                : new ArrayList<>();
        return new BookingResponse(
                booking.getId(),
                booking.getIdClient(),
                booking.getClientName(),
                booking.getIdRoom(),
                booking.getBeginDate(),
                booking.getEndDate(),
                booking.getPersonCount(),
                booking.getBookingPrice(),
                booking.getPaymentStatus() != null ? booking.getPaymentStatus().name() : null,
                booking.getPromocodeName(),
                optionResponses
        );
    }
}
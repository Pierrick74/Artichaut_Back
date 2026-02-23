package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.booking.BookingRequest;
import com.hotelArtichaut.back.adapter.in.web.booking.BookingResponse;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.port.in.booking.BookingCommandUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureTestRestTemplate
public class BookingRestAdapterTestIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookingCommandUseCase bookingCommandUseCase;

    @Test
    public void testGetAllBookings() {
        Booking booking = new Booking();
        booking.setIdClient(1);
        booking.setIdRoom(1);
        booking.setBeginDate(LocalDate.of(2024, 3, 1));
        booking.setEndDate(LocalDate.of(2024, 4, 1));
        booking.setPersonCount(2);
        booking.setBookingPrice(25);

        bookingCommandUseCase.create(booking);

        ResponseEntity<BookingResponse[]> response = restTemplate.getForEntity(
                "/api/bookings", BookingResponse[].class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSizeGreaterThanOrEqualTo(1);
        assertThat(response.getBody()[0].getClientId()).isEqualTo(1);
    }

    @Test
    public void testCreateBooking() {
        BookingRequest request = new BookingRequest();
        request.setClientId(1);
        request.setRoomId(1);
        request.setBeginDate(LocalDate.of(2024, 3, 1));
        request.setEndDate(LocalDate.of(2024, 4, 1));
        request.setPersonCount(2);
        request.setIsPro(false);

        ResponseEntity<BookingResponse> response = restTemplate.postForEntity(
                "/api/bookings",
                request,
                BookingResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getPersonCount()).isEqualTo(2);
        assertThat(response.getBody().getClientId()).isEqualTo(1);
    }
}
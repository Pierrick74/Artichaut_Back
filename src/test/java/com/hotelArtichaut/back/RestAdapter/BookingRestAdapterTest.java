package com.hotelArtichaut.back.RestAdapter;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelArtichaut.back.adapter.in.web.adapter.BookingRestAdapter;
import com.hotelArtichaut.back.adapter.in.web.booking.BookingRequest;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.port.in.booking.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.booking.BookingQueryUseCase;
import com.hotelArtichaut.back.infrastructure.security.JwtAuthenticationFilter;
import com.hotelArtichaut.back.infrastructure.security.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static com.hotelArtichaut.back.domain.model.PaymentStatus.PENDING;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingRestAdapter.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class BookingRestAdapterTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookingCommandUseCase bookingCommandUseCase;
    @MockitoBean
    private BookingQueryUseCase bookingQueryUseCase;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockitoBean
    private AuthenticationProvider authenticationProvider;



    @Test
    public void testGetAllBookings() throws Exception {
        //Mock Data
        Booking booking = new Booking();
        booking.setId(1);
        booking.setIdClient(1);
        booking.setIdRoom(1);
        booking.setBeginDate(LocalDate.of(2024, 3, 1));
        booking.setEndDate(LocalDate.of(2024, 4, 1));
        booking.setPersonCount(2);
        booking.setBookingPrice(25);
        booking.setPaymentStatus(PENDING);
        booking.setPromocodeName("testPromocode");

        List<Booking> bookings = Arrays.asList(booking);

        // Mock the service method
        Mockito.when(bookingQueryUseCase.getAll()).thenReturn(bookings);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].clientId", is(1)));
    }

    @Test
    public void testCreateBooking() throws Exception {
        // Build the request DTO (what the controller expects)
        BookingRequest request = new BookingRequest();
        request.setClientId(1);
        request.setRoomType("Double");
        request.setBeginDate(LocalDate.of(2024, 3, 1));
        request.setEndDate(LocalDate.of(2024, 4, 1));
        request.setPersonCount(2);
        request.setIsPro(false);

        // Build the domain object returned by the mock service
        Booking booking = new Booking();
        booking.setId(1);
        booking.setIdClient(1);
        booking.setIdRoom(1);
        booking.setBeginDate(LocalDate.of(2024, 3, 1));
        booking.setEndDate(LocalDate.of(2024, 4, 1));
        booking.setPersonCount(2);
        booking.setBookingPrice(25);
        booking.setPaymentStatus(PENDING);

        // Mock the service method
        Mockito.when(bookingCommandUseCase.create(any(Booking.class))).thenReturn(booking);

        // Perform POST request and verify response
        mockMvc.perform(MockMvcRequestBuilders.post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.personCount", is(2)))
                .andExpect(jsonPath("$.clientId", is(1)));
    }
}

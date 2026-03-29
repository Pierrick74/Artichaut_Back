package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.booking.BookingRequest;
import com.hotelArtichaut.back.adapter.in.web.booking.BookingResponse;
import com.hotelArtichaut.back.adapter.in.web.option.OptionBookingRequest;
import com.hotelArtichaut.back.adapter.out.persistence.entity.OptionJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.PromocodeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomTypeSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeSpringDataRepository;
import com.hotelArtichaut.back.domain.model.PriceMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
//import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.hotelArtichaut.back.config.TestSecurityConfiguration;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class BookingRestAdapterTestIT {

    private static final int CLIENT_1 = 1;
    private static final int CLIENT_2 = 2;
    private static final String ROOM_TYPE_NAME = "Double";
    private static final LocalDate START_DATE = LocalDate.of(2024, 3, 1);
    private static final LocalDate END_DATE = LocalDate.of(2024, 4, 1);
    private static final int PERSON_COUNT = 2;
    private static final String PROMOCODE_VALIDE = "PROMO_VALIDE";
    private static final String PROMOCODE_INVALIDE = "PROMO_INVALIDE";
    private static final String PROMOCODE_GONE = "PROMO_GONE";
    private static final String OPTION_NAME = "OPTION_TEST";

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookingSpringDataRepository bookingSpringDataRepository;

    @Autowired
    private OptionBookingSpringDataRepository optionBookingSpringDataRepository;

    @Autowired
    private OptionSpringDataRepository optionSpringDataRepository;

    @Autowired
    private PromocodeSpringDataRepository promocodeSpringDataRepository;

    @Autowired
    private RoomSpringDataRepository roomSpringDataRepository;

    @Autowired
    private RoomTypeSpringDataRepository roomTypeSpringDataRepository;

    @BeforeEach
    void setUp() {
        optionBookingSpringDataRepository.deleteAll();
        bookingSpringDataRepository.deleteAll();
        promocodeSpringDataRepository.deleteAll();
        optionSpringDataRepository.deleteAll();
        roomSpringDataRepository.deleteAll();
        roomTypeSpringDataRepository.deleteAll();

        int typeId = roomTypeSpringDataRepository.save(RoomTypeJpaEntity.builder()
                .typeName(ROOM_TYPE_NAME).priceRoom(100).capacityRoom(2).sizeRoom(25).build()).getIdType();
        roomSpringDataRepository.save(RoomJpaEntity.builder().roomNumber(101).idType(typeId).isAvailable(true).build());
        roomSpringDataRepository.save(RoomJpaEntity.builder().roomNumber(102).idType(typeId).isAvailable(true).build());
    }

    private void createOption() {
        optionSpringDataRepository.save(OptionJpaEntity.builder()
                .nameOption(OPTION_NAME)
                .priceOption(50)
                .priceMode(PriceMode.PER_NIGHT)
                .build());
    }

    private BookingRequest createBookingRequest(int clientId, String roomType, LocalDate beginDate, LocalDate endDate, int personCount, boolean isPro) {
        BookingRequest request = new BookingRequest();
        request.setClientId(clientId);
        request.setRoomType(roomType);
        request.setBeginDate(beginDate);
        request.setEndDate(endDate);
        request.setPersonCount(personCount);
        request.setIsPro(isPro);
        return request;
    }

    private BookingRequest createBookingRequest(int clientId, String roomType, LocalDate beginDate, LocalDate endDate, int personCount, boolean isPro, String promocodeName) {
        BookingRequest request = createBookingRequest(clientId, roomType, beginDate, endDate, personCount, isPro);
        request.setPromocodeName(promocodeName);
        return request;
    }

    private BookingRequest createBookingRequest(int clientId, String roomType, LocalDate beginDate, LocalDate endDate, int personCount, boolean isPro, String promocodeName, List<OptionBookingRequest> optionBookings) {
        BookingRequest request = createBookingRequest(clientId, roomType, beginDate, endDate, personCount, isPro, promocodeName);
        request.setOptionBookings(optionBookings);
        return request;
    }

    private void createValidePromocode() {
        PromocodeJpaEntity promocode = PromocodeJpaEntity.builder()
                .name(PROMOCODE_VALIDE)
                .reduction(10f)
                .beginDate(LocalDate.now().minusYears(1))
                .endDate(LocalDate.now().plusYears(1))
                .build();
        promocodeSpringDataRepository.save(promocode);
    }

    private void createGonePromocode() {
        PromocodeJpaEntity promocode = PromocodeJpaEntity.builder()
                .name(PROMOCODE_GONE)
                .reduction(10f)
                .beginDate(LocalDate.now().minusMonths(2))
                .endDate(LocalDate.now().minusMonths(1))
                .build();
        promocodeSpringDataRepository.save(promocode);
    }

    // ==================== GET /api/bookings ====================

    @Test
    void test_GivenDatabaseHaveBooking_WhenGetAllBooking_ThenShouldReceiveOneBooking() {
        // Given
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When
        ResponseEntity<BookingResponse[]> response = restTemplate.getForEntity(
                "/api/bookings", BookingResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getClientId()).isEqualTo(CLIENT_1);
        assertThat(response.getBody()[0].getRoomId()).isGreaterThan(0);
        assertThat(response.getBody()[0].getPersonCount()).isEqualTo(PERSON_COUNT);
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenGetOneBooking_ThenShouldReturnTheBooking() {
        // Given
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<BookingResponse> response = restTemplate.getForEntity(
                "/api/bookings/" + id, BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getClientId()).isEqualTo(CLIENT_1);
        assertThat(response.getBody().getRoomId()).isGreaterThan(0);
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenGetOneBooking_ThenShouldReturnTheBooking() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/999", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void test_GivenNoBookingInDatabase_WhenGetAllBooking_ThenShouldReturnArrayEmpty() {
        // Given : table vide

        // When
        ResponseEntity<BookingResponse[]> response = restTemplate.getForEntity(
                "/api/bookings", BookingResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ==================== GET /api/bookings/client/{id} ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenGetBookinsOfClient_ThenShouldReturnBookings() {
        // Given : avoir un booking présent pour CLIENT_1
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When
        ResponseEntity<BookingResponse[]> response = restTemplate.getForEntity(
                "/api/bookings/client/" + CLIENT_1, BookingResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getClientId()).isEqualTo(CLIENT_1);
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenGetBookinsOfClient_ThenShouldReturnArrayEmpty() {
        // Given : table vide

        // When
        ResponseEntity<BookingResponse[]> response = restTemplate.getForEntity(
                "/api/bookings/client/" + CLIENT_1, BookingResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Disabled("En attente d'une validation Client dans le service : actuellement retourne 200 + liste vide au lieu de 404")
    @Test
    void test_GivenHaveNoBookingInDatabase_WhenGetBookinsOfClientNotInDatabase_ThenShouldReturn404() {
        // Given : table vide, CLIENT_2 n'existe pas en BDD

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/client/" + CLIENT_2, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== POST /api/bookings ====================

    @Test
    void test_GivenNoBookingInDatabase_WhenPostBooking_ThenShouldReturnInputBooking() {
        // Given : table vide
        BookingRequest request = createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false);

        // When
        ResponseEntity<BookingResponse> response = restTemplate.postForEntity(
                "/api/bookings", request, BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getClientId()).isEqualTo(CLIENT_1);
        assertThat(response.getBody().getRoomId()).isGreaterThan(0);
        assertThat(response.getBody().getPersonCount()).isEqualTo(PERSON_COUNT);
        assertThat(response.getBody().getBeginDate()).isEqualTo(START_DATE);
        assertThat(response.getBody().getEndDate()).isEqualTo(END_DATE);
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenPostBookingWithSameClient_ThenShouldReturn400AndBookingAlreadyExiste() {
        // Given : poster un premier booking
        BookingRequest request = createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false);
        restTemplate.postForEntity("/api/bookings", request, BookingResponse.class);

        // When : poster le meme booking une deuxieme fois (meme client, memes dates)
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/bookings", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("réservation déjà présente pour ce client");
    }

    @Test
    void test_GivenAllRoomsBooked_WhenPostBooking_ThenShouldReturn400NoRoomAvailable() {
        // Given : réserver toutes les chambres de ce type (2 chambres, 2 clients)
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_2, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When : un 3e client essaie de réserver le meme type aux memes dates
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/bookings",
                createBookingRequest(3, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Aucune chambre disponible pour ce type");
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenPostBookingWithSameDateAndIdClient_ThenShouldReturn400AndBookingAlreadyExiste() {
        // Given : poster un premier booking
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When : poster un booking avec meme date et meme client, room different
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("réservation déjà présente pour ce client");
    }

    // ==================== PUT /api/bookings/{id} ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenUpdateBooking_ThenShouldReturnBookingUpdated() {
        // Given : avoir un booking présent
        createValidePromocode();

        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When : modifier le booking
        BookingRequest updateRequest = createBookingRequest(CLIENT_2, ROOM_TYPE_NAME, START_DATE, END_DATE, 3, false);
        updateRequest.setPromocodeName(PROMOCODE_VALIDE);
        ResponseEntity<BookingResponse> response = restTemplate.exchange(
                "/api/bookings/" + id,
                org.springframework.http.HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getClientId()).isEqualTo(CLIENT_2);
        assertThat(response.getBody().getRoomId()).isGreaterThan(0);
        assertThat(response.getBody().getPersonCount()).isEqualTo(3);
        assertThat(response.getBody().getPromocode()).isEqualTo(PROMOCODE_VALIDE);
    }

    // ==================== GET /api/bookings/{id}/price ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenGetPriceOfBooking_ThenShouldReturnPrice() {
        // Given : avoir un booking présent
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/" + id + "/price", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).contains("price");
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenGetPriceOfBooking_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/999/price", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== DELETE /api/bookings/{id} ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenDeleteBooking_ThenShouldReturn204() {
        // Given : avoir un booking présent
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/bookings/" + id,
                org.springframework.http.HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenDeleteBooking_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/999",
                org.springframework.http.HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== PATCH /api/bookings/{id}/payment ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenupdateBookingpayement_ThenShouldReturnBooking() {
        // Given : avoir un booking présent
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();
        assertThat(created.getBody().getPaymentStatus()).isEqualTo("PENDING");

        // When
        ResponseEntity<BookingResponse> response = restTemplate.exchange(
                "/api/bookings/" + id + "/payment?status=CAPTURED",
                org.springframework.http.HttpMethod.PATCH,
                null,
                BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getPaymentStatus()).isEqualTo("CAPTURED");
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenupdateBookingpayement_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/999/payment?status=CAPTURED",
                org.springframework.http.HttpMethod.PATCH,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== PATCH /api/bookings/{id}/promocode ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenupdateBookingPromocode_ThenShouldReturnBooking() {
        // Given : avoir un booking présent + un promocode valide
        createValidePromocode();
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<BookingResponse> response = restTemplate.exchange(
                "/api/bookings/" + id + "/promocode?promocodeName=" + PROMOCODE_VALIDE,
                org.springframework.http.HttpMethod.PATCH,
                null,
                BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getPromocode()).isEqualTo(PROMOCODE_VALIDE);
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenupdateBookingPromocode_ThenShouldReturn404() {
        // Given : table vide
        createValidePromocode();

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/999/promocode?promocodeName=" + PROMOCODE_VALIDE,
                org.springframework.http.HttpMethod.PATCH,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }


    @Test
    void test_GivenHaveBookingInDatabase_WhenupdateBookingPromocodeInvalide_ThenShouldReturn404() {
        // Given : avoir un booking présent + un promocode valide
        createValidePromocode();
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/" + id + "/promocode?promocodeName=" + PROMOCODE_INVALIDE,
                HttpMethod.PATCH,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("promocode inconnu ou dépassé");
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenupdateBookingPromocodeGone_ThenShouldReturn404() {
        // Given : avoir un booking présent + un promocode expiré
        createGonePromocode();
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/" + id + "/promocode?promocodeName=" + PROMOCODE_GONE,
                HttpMethod.PATCH,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("promocode inconnu ou dépassé");
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenPostBookingWithUnknownPromocode_ThenShouldReturn400AndPromocodeNotExist() {
        // Given : avoir un promocode en base
        createValidePromocode();

        // When : booking avec un promocode inconnu
        BookingRequest request = createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false);
        request.setPromocodeName("PROMO_INCONNU");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/bookings", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("promocode inconnu ou dépassé");
    }

    // ==================== POST /api/bookings/{id}/options ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenPostNewOption_ThenShouldReturnBookingWithNewOption() {
        // Given : avoir un booking + une option en BDD
        createOption();
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int bookingId = created.getBody().getId();

        // When
        OptionBookingRequest optionRequest = new OptionBookingRequest(OPTION_NAME, 1);
        ResponseEntity<BookingResponse> response = restTemplate.postForEntity(
                "/api/bookings/" + bookingId + "/options", optionRequest, BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getOptionBookings()).hasSize(1);
        assertThat(response.getBody().getOptionBookings().get(0).getNameOption()).isEqualTo(OPTION_NAME);
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenPostNewOption_ThenShouldReturn404() {
        // Given : table vide + option en BDD
        createOption();

        // When
        OptionBookingRequest optionRequest = new OptionBookingRequest(OPTION_NAME, 1);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/bookings/999/options", optionRequest, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenPostNewUnknownOption_ThenShouldReturn404() {
        // Given : avoir un booking en BDD, option inconnue (non présente en base)
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int bookingId = created.getBody().getId();

        // When
        OptionBookingRequest optionRequest = new OptionBookingRequest("OPTION_INCONNU", 1);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/bookings/" + bookingId + "/options", optionRequest, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("OPTION_INCONNU");
    }

    // ==================== GET /api/bookings/availability ====================

    @Test
    void test_GivenNoBookingInDatabase_WhenGetAvailability_ThenShouldReturnAllRoomsAvailable() {
        // Given

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/availability?beginDate=" + START_DATE + "&endDate=" + END_DATE, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"totalRooms\":2");
        assertThat(response.getBody()).contains("\"availableRooms\":2");
        assertThat(response.getBody()).contains("\"typeName\":\"Double\"");
    }

    @Test
    void test_GivenOneBookingInDatabase_WhenGetAvailability_ThenShouldReturnOneRoomAvailable() {
        // Given
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/availability?beginDate=" + START_DATE + "&endDate=" + END_DATE, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"totalRooms\":2");
        assertThat(response.getBody()).contains("\"availableRooms\":1");
    }

    @Test
    void test_GivenAllRoomsBooked_WhenGetAvailability_ThenShouldReturnZeroAvailable() {
        // Given : 2 bookings = toutes les chambres prises
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_2, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/availability?beginDate=" + START_DATE + "&endDate=" + END_DATE, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"totalRooms\":2");
        assertThat(response.getBody()).contains("\"availableRooms\":0");
    }

    @Test
    void test_GivenBookingOnDifferentPeriod_WhenGetAvailability_ThenShouldReturnAllRoomsAvailable() {
        // Given : 1 booking sur une période différente
        restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);

        // When : chercher la dispo sur une autre période (pas de chevauchement)
        LocalDate otherStart = LocalDate.of(2024, 5, 1);
        LocalDate otherEnd = LocalDate.of(2024, 6, 1);
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/bookings/availability?beginDate=" + otherStart + "&endDate=" + otherEnd, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"totalRooms\":2");
        assertThat(response.getBody()).contains("\"availableRooms\":2");
    }

    // ==================== DELETE /api/bookings/{id}/options/{optionBookingId} ====================

    @Test
    void test_GivenHaveBookingInDatabase_WhenDeleteOptionID_ThenShouldReturnBooking() {
        // Given : avoir un booking avec une option
        createOption();
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int bookingId = created.getBody().getId();

        ResponseEntity<BookingResponse> withOption = restTemplate.postForEntity(
                "/api/bookings/" + bookingId + "/options",
                new OptionBookingRequest(OPTION_NAME, 1),
                BookingResponse.class);
        assert withOption.getBody() != null;
        int optionBookingId = withOption.getBody().getOptionBookings().get(0).getId();

        // When
        ResponseEntity<BookingResponse> response = restTemplate.exchange(
                "/api/bookings/" + bookingId + "/options/" + optionBookingId,
                HttpMethod.DELETE, null, BookingResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getOptionBookings()).isEmpty();
    }

    @Test
    void test_GivenHaveBookingInDatabase_WhenDeleteWithUnknownOptionID_ThenShouldReturn404() {
        // Given : avoir un booking en BDD
        ResponseEntity<BookingResponse> created = restTemplate.postForEntity("/api/bookings",
                createBookingRequest(CLIENT_1, ROOM_TYPE_NAME, START_DATE, END_DATE, PERSON_COUNT, false),
                BookingResponse.class);
        assert created.getBody() != null;
        int bookingId = created.getBody().getId();

        // When : supprimer une option avec un id inexistant
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/" + bookingId + "/options/999",
                HttpMethod.DELETE, null, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void test_GivenHaveNoBookingInDatabase_WhenDeleteOption_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/bookings/999/options/1",
                HttpMethod.DELETE, null, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
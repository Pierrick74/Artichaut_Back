package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.RoomRequest;
import com.hotelArtichaut.back.adapter.in.web.RoomResponse;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomTypeSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingSpringDataRepository;
import com.hotelArtichaut.back.config.TestSecurityConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class RoomRestAdapterTestIT {

    private static final String ROOM_TYPE_NAME = "Standard";
    private static final int PRICE = 100;
    private static final int CAPACITY = 2;
    private static final int SIZE = 20;
    private static final int ROOM_NUMBER_1 = 101;
    private static final int ROOM_NUMBER_2 = 102;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OptionBookingSpringDataRepository optionBookingSpringDataRepository;

    @Autowired
    private BookingSpringDataRepository bookingSpringDataRepository;

    @Autowired
    private RoomSpringDataRepository roomSpringDataRepository;

    @Autowired
    private RoomTypeSpringDataRepository roomTypeSpringDataRepository;

    private int typeId;

    @BeforeEach
    void setUp() {
        optionBookingSpringDataRepository.deleteAll();
        bookingSpringDataRepository.deleteAll();
        roomSpringDataRepository.deleteAll();
        roomTypeSpringDataRepository.deleteAll();

        typeId = roomTypeSpringDataRepository.save(RoomTypeJpaEntity.builder()
                .typeName(ROOM_TYPE_NAME).priceRoom(PRICE).capacityRoom(CAPACITY).sizeRoom(SIZE).build()).getIdType();
    }

    private RoomRequest createRoomRequest(int roomNumber, int idType, boolean available) {
        return new RoomRequest(roomNumber, idType, available);
    }

    // ==================== GET /api/rooms ====================

    @Test
    void test_GivenDatabaseHaveRooms_WhenGetAllRooms_ThenShouldReceiveOneRooms() {
        // Given
        roomSpringDataRepository.save(RoomJpaEntity.builder()
                .roomNumber(ROOM_NUMBER_1).idType(typeId).isAvailable(true).build());

        // When
        ResponseEntity<RoomResponse[]> response = restTemplate.getForEntity("/api/rooms", RoomResponse[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getRoomNumber()).isEqualTo(ROOM_NUMBER_1);
    }

    @Test
    void test_GivenNoRoomsInDatabase_WhenGetAllRooms_ThenShouldReturnArrayEmpty() {
        // Given : table vide

        // When
        ResponseEntity<RoomResponse[]> response = restTemplate.getForEntity("/api/rooms", RoomResponse[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ==================== POST /api/rooms ====================

    @Test
    void test_GivenNoRoomsInDatabase_WhenPostRooms_ThenShouldReturnInputRooms() {
        // Given : table vide
        RoomRequest request = createRoomRequest(ROOM_NUMBER_1, typeId, true);

        // When
        ResponseEntity<RoomResponse> response = restTemplate.postForEntity("/api/rooms", request, RoomResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRoomNumber()).isEqualTo(ROOM_NUMBER_1);
        assertThat(response.getBody().getIdType()).isEqualTo(typeId);
        assertThat(response.getBody().isAvailable()).isTrue();
    }

    @Test
    void test_GivenHaveRoomsInDatabase_WhenPostBooking_ThenShouldReturn400AndRoomsAlreadyExiste() {
        // Given : avoir une chambre déjà présente
        RoomRequest request = createRoomRequest(ROOM_NUMBER_1, typeId, true);
        restTemplate.postForEntity("/api/rooms", request, RoomResponse.class);

        // When : poster la même chambre une deuxième fois
        ResponseEntity<String> response = restTemplate.postForEntity("/api/rooms", request, String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("chambre déjà présente avec ce numero");
    }

    @Test
    void test_GivenHaveRoomsInDatabase_WhenPostRoomsWithSameRomNumber_ThenShouldReturn400AndRoomsAlreadyExiste() {
        // Given : avoir une chambre avec le numéro ROOM_NUMBER_1
        restTemplate.postForEntity("/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, true), RoomResponse.class);

        // When : poster une autre chambre avec le même numéro
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, false), String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("chambre déjà présente avec ce numero");
    }

    // ==================== GET /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenGetOneRooms_ThenShouldReturnTheRooms() {
        // Given : avoir une chambre présente
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, true), RoomResponse.class
        );
        assert created.getBody() != null;
        int id = created.getBody().getIdRoom();

        // When
        ResponseEntity<RoomResponse> response = restTemplate.getForEntity("/api/rooms/" + id, RoomResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(id);
        assertThat(response.getBody().getRoomNumber()).isEqualTo(ROOM_NUMBER_1);
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenGetOneRooms_ThenShouldReturnTheRooms() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity("/api/rooms/999", String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== PUT /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenUpdateRooms_ThenShouldReturnRoomsUpdated() {
        // Given : avoir une chambre présente
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, true), RoomResponse.class
        );
        assert created.getBody() != null;
        int id = created.getBody().getIdRoom();

        // When : modifier la chambre
        RoomRequest updateRequest = createRoomRequest(ROOM_NUMBER_2, typeId, false);
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                RoomResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(id);
        assertThat(response.getBody().getRoomNumber()).isEqualTo(ROOM_NUMBER_2);
        assertThat(response.getBody().isAvailable()).isFalse();
    }

    // ==================== DELETE /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenDeleteRooms_ThenShouldReturn204() {
        // Given : avoir une chambre présente
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, true), RoomResponse.class
        );
        assert created.getBody() != null;
        int id = created.getBody().getIdRoom();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/rooms/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenDeleteRooms_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/rooms/999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== PATCH /api/rooms/{id}/availability ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenupdateRoomAvailable_ThenShouldReturnRooms() {
        // Given : avoir une chambre présente (disponible)
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, true), RoomResponse.class
        );
        assert created.getBody() != null;
        int id = created.getBody().getIdRoom();

        // When : modifier la disponibilité à false
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + id + "/availability?available=false",
                HttpMethod.PATCH,
                null,
                RoomResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(id);
        assertThat(response.getBody().isAvailable()).isFalse();
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenupdateRoomsavailability_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/rooms/999/availability?available=false",
                HttpMethod.PATCH,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== PATCH /api/rooms/{id}/type ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenupdateRoomType_ThenShouldReturnRooms() {
        // Given : avoir une chambre présente + un nouveau type de chambre
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, typeId, true), RoomResponse.class
        );
        assert created.getBody() != null;
        int id = created.getBody().getIdRoom();

        int newTypeId = roomTypeSpringDataRepository.save(RoomTypeJpaEntity.builder()
                .typeName("Suite").priceRoom(200).capacityRoom(4).sizeRoom(40).build()).getIdType();

        // When : modifier le type de la chambre
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + id + "/type?typeId=" + newTypeId,
                HttpMethod.PATCH,
                null,
                RoomResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(id);
        assertThat(response.getBody().getIdType()).isEqualTo(newTypeId);
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenupdateRoomsType_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/rooms/999/type?typeId=" + typeId,
                HttpMethod.PATCH,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
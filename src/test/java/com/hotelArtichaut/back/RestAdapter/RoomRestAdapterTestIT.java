package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.room.RoomRequest;
import com.hotelArtichaut.back.adapter.in.web.room.RoomResponse;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomTypeSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingSpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.hotelArtichaut.back.config.TestSecurityConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class RoomRestAdapterTestIT {

    private static final int ROOM_NUMBER_1 = 101;
    private static final int ROOM_NUMBER_2 = 102;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookingSpringDataRepository bookingSpringDataRepository;

    @Autowired
    private OptionBookingSpringDataRepository optionBookingSpringDataRepository;

    @Autowired
    private RoomSpringDataRepository roomSpringDataRepository;

    @Autowired
    private RoomTypeSpringDataRepository roomTypeSpringDataRepository;

    private int savedTypeId;

    @BeforeEach
    void setUp() {
        optionBookingSpringDataRepository.deleteAll();
        bookingSpringDataRepository.deleteAll();
        roomSpringDataRepository.deleteAll();
        roomTypeSpringDataRepository.deleteAll();
        savedTypeId = roomTypeSpringDataRepository.save(RoomTypeJpaEntity.builder()
                .typeName("Double").priceRoom(100).capacityRoom(2).sizeRoom(25).build()).getIdType();
    }

    private RoomRequest createRoomRequest(int roomNumber, int idType, boolean available) {
        RoomRequest request = new RoomRequest();
        request.setRoomNumber(roomNumber);
        request.setIdType(idType);
        request.setAvailable(available);
        return request;
    }


    // ==================== POST /api/rooms ====================

    @Test
    void test_GivenNoRoomsInDatabase_WhenPostRooms_ThenShouldReturnInputRooms() {
        // Given : table vide

        // When
        ResponseEntity<RoomResponse> response = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class
        );

        // Then : le Room d'entrée + 201
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRoomNumber()).isEqualTo(ROOM_NUMBER_1);
        assertThat(response.getBody().getIdType()).isEqualTo(savedTypeId);
        assertThat(response.getBody().isAvailable()).isTrue();
    }

    @Test
    void test_GivenHaveRoomsInDatabase_WhenPostBooking_ThenShouldReturn400AndRoomsAlreadyExiste() {
        // Given : avoir un Room présent
        restTemplate.postForEntity("/api/rooms",
                createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class);

        // When : poster le même numéro de chambre une deuxième fois
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), String.class
        );

        // Then : 400 + "chambre déjà présente"
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("chambre déjà présente");
    }


    // ==================== GET /api/rooms ====================

    @Test
    void test_GivenDatabaseHaveRooms_WhenGetAllRooms_ThenShouldReceiveOneRooms() {
        // Given : avoir un Room
        restTemplate.postForEntity("/api/rooms",
                createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class);

        // When
        ResponseEntity<RoomResponse[]> response = restTemplate.getForEntity(
                "/api/rooms", RoomResponse[].class
        );

        // Then : le Room entrée
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getRoomNumber()).isEqualTo(ROOM_NUMBER_1);
    }

    @Test
    void test_GivenNoRoomsInDatabase_WhenGetAllRooms_ThenShouldReturnArrayEmpty() {
        // Given : table vide

        // When
        ResponseEntity<RoomResponse[]> response = restTemplate.getForEntity(
                "/api/rooms", RoomResponse[].class
        );

        // Then : un array vide
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void test_GivenHaveRoomsInDatabase_WhenPostRoomsWithSameRomNumber_ThenShouldReturn400AndRoomsAlreadyExiste() {
        // Given : avoir un Room présent
        restTemplate.postForEntity("/api/rooms",
                createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class);

        // When : poster le même numéro de chambre une deuxième fois
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), String.class
        );

        // Then : 400 + "chambre déjà présente"
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("chambre déjà présente");
    }


    // ==================== GET /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenGetOneRooms_ThenShouldReturnTheRooms() {
        // Given : avoir un Room présent
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int roomId = created.getBody().getIdRoom();

        // When
        ResponseEntity<RoomResponse> response = restTemplate.getForEntity(
                "/api/rooms/" + roomId, RoomResponse.class
        );

        // Then : 200 + le Room correspondant
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(roomId);
        assertThat(response.getBody().getRoomNumber()).isEqualTo(ROOM_NUMBER_1);
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenGetOneRooms_ThenShouldReturnTheRooms() {
        // Given : table vide

        // When : récupérer un Room qui n'existe pas
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/rooms/9999", String.class
        );

        // Then : 404
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }


    // ==================== PUT /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenUpdateRooms_ThenShouldReturnRoomsUpdated() {
        // Given : avoir un Room présent
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int roomId = created.getBody().getIdRoom();

        // When : modifier le Room
        RoomRequest updateRequest = createRoomRequest(ROOM_NUMBER_2, savedTypeId, false);
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + roomId,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                RoomResponse.class
        );

        // Then : 200 + le Room mis à jour
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRoomNumber()).isEqualTo(ROOM_NUMBER_2);
        assertThat(response.getBody().isAvailable()).isFalse();
    }


    // ==================== DELETE /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenDeleteRooms_ThenShouldReturn204() {
        // Given : avoir un Room présent
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int roomId = created.getBody().getIdRoom();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/rooms/" + roomId,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then : 204
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenDeleteRooms_ThenShouldReturn404() {
        // Given : table vide

        // When : supprimer un Room qui n'existe pas
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/rooms/9999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then : 404
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }


    // ==================== PATCH /api/rooms/{id} ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenupdateRoomAvailable_ThenShouldReturnRooms() {
        // Given : avoir un Room présent (disponible)
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int roomId = created.getBody().getIdRoom();

        // When : modifier la disponibilité à false
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + roomId + "?available=false",
                HttpMethod.PATCH,
                null,
                RoomResponse.class
        );

        // Then : 200 + Room mis à jour
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(roomId);
        assertThat(response.getBody().isAvailable()).isFalse();
    }

    @Test
    void test_GivenHaveRoomsInDatabase_WhenupdateRoomAvailableToTrue_ThenShouldReturnRooms() {
        // Given : avoir un Room présent (disponible)
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, false), RoomResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int roomId = created.getBody().getIdRoom();

        // When : modifier la disponibilité à false
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + roomId + "?available=true",
                HttpMethod.PATCH,
                null,
                RoomResponse.class
        );

        // Then : 200 + Room mis à jour
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(roomId);
        assertThat(response.getBody().isAvailable()).isTrue();
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenupdateRoomsavailability_ThenShouldReturn404() {
        // Given : table vide

        // When : modifier la disponibilité d'un Room inexistant
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/rooms/9999?available=false",
                HttpMethod.PATCH,
                null,
                String.class
        );

        // Then : 404
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }


    // ==================== PATCH /api/rooms/{id}/type ====================

    @Test
    void test_GivenHaveRoomsInDatabase_WhenupdateRoomType_ThenShouldReturnRooms() {
        // Given : avoir un Room présent + un second type
        ResponseEntity<RoomResponse> created = restTemplate.postForEntity(
                "/api/rooms", createRoomRequest(ROOM_NUMBER_1, savedTypeId, true), RoomResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int roomId = created.getBody().getIdRoom();

        int newTypeId = roomTypeSpringDataRepository.save(
                RoomTypeJpaEntity.builder().typeName("Suite").priceRoom(200).capacityRoom(4).sizeRoom(50).build()
        ).getIdType();

        // When : modifier le type
        ResponseEntity<RoomResponse> response = restTemplate.exchange(
                "/api/rooms/" + roomId + "/type?idType=" + newTypeId,
                HttpMethod.PATCH,
                null,
                RoomResponse.class
        );

        // Then : 200 + Room avec le nouveau type
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdRoom()).isEqualTo(roomId);
        assertThat(response.getBody().getIdType()).isEqualTo(newTypeId);
        assertThat(response.getBody().getTypeName()).isEqualTo("Suite");
    }

    @Test
    void test_GivenHaveNoRoomsInDatabase_WhenupdateRoomsType_ThenShouldReturn404() {
        // Given : table vide

        // When : modifier le type d'un Room inexistant
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/rooms/9999/type?idType=" + savedTypeId,
                HttpMethod.PATCH,
                null,
                String.class
        );

        // Then : 404
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
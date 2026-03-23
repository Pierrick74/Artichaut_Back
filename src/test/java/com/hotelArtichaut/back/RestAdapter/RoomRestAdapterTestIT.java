package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.room.RoomRequest;
import com.hotelArtichaut.back.adapter.in.web.room.RoomResponse;
import com.hotelArtichaut.back.adapter.out.persistence.entity.RoomTypeJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.RoomTypeSpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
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
    private RoomSpringDataRepository roomSpringDataRepository;

    @Autowired
    private RoomTypeSpringDataRepository roomTypeSpringDataRepository;

    private int savedTypeId;

    @BeforeEach
    void setUp() {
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
}
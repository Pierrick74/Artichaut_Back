package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.promocode.PromocodeRequest;
import com.hotelArtichaut.back.adapter.in.web.promocode.PromocodeResponse;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeSpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
//import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.hotelArtichaut.back.config.TestSecurityConfiguration;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
//@AutoConfigureTestRestTemplate
public class PromocodeRestAdapterTestIT {

    private static final String PROMOCODE_NAME = "PROMOCODE";
    private static final Float PROMOCODE_REDUCTION = 10F;
    private static final LocalDate START_DATE = LocalDate.of(2024, 3, 1);
    private static final LocalDate END_DATE = LocalDate.of(2024, 4, 1);

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PromocodeSpringDataRepository promocodeSpringDataRepository;

    @BeforeEach
    void setUp() {
        promocodeSpringDataRepository.deleteAll();
    }

    private PromocodeRequest createPromocodeRequest(String name, Float reduction, LocalDate startDate, LocalDate endDate) {
        PromocodeRequest request = new PromocodeRequest();
        request.setName(name);
        request.setReduction(reduction);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        return request;
    }

    // ==================== GET /api/options ====================

    @Test
    void test_GivenDatabaseHavePromocode_WhenGetAllPromocode_ThenShouldReceivePromocode() {
        // Given
        restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);

        // When
        ResponseEntity<PromocodeResponse[]> response = restTemplate.getForEntity(
                "/api/promocodes", PromocodeResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getName()).isEqualTo(PROMOCODE_NAME);
        assertThat(response.getBody()[0].getReduction()).isEqualTo(PROMOCODE_REDUCTION);
        assertThat(response.getBody()[0].getStartDate()).isEqualTo(START_DATE);
        assertThat(response.getBody()[0].getEndDate()).isEqualTo(END_DATE);
    }

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenGetAllPromocode_ThenShouldReceive400() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        ResponseEntity<PromocodeResponse[]> response = restTemplate.getForEntity(
                "/api/promocodes", PromocodeResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ==================== GET /api/promocodes/{id} ====================

    @Test
    void test_GivenDatabaseHavePromocode_WhenGetPromocodeByID_ThenSouldReturnPromocode() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        ResponseEntity<PromocodeResponse> response = restTemplate.getForEntity(
                "/api/promocodes/" + id, PromocodeResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getName()).isEqualTo(PROMOCODE_NAME);
        assertThat(response.getBody().getReduction()).isEqualTo(PROMOCODE_REDUCTION);
        assertThat(response.getBody().getStartDate()).isEqualTo(START_DATE);
        assertThat(response.getBody().getEndDate()).isEqualTo(END_DATE);
    }

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenGetPromocodeByID_ThenSouldReturn404() {
        // Given : table vide (cleared in @BeforeEach)

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/promocodes/99999", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("99999");
    }

    // ==================== POST /api/bookings ====================

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenPostPromocode_ThenShouldReceivePromocode() {
        // Given : table vide
        PromocodeRequest request = createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE);

        // When
        ResponseEntity<PromocodeResponse> response = restTemplate.postForEntity(
                "/api/promocodes", request, PromocodeResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo(PROMOCODE_NAME);
        assertThat(response.getBody().getReduction()).isEqualTo(PROMOCODE_REDUCTION);
        assertThat(response.getBody().getStartDate()).isEqualTo(START_DATE);
        assertThat(response.getBody().getEndDate()).isEqualTo(END_DATE);
    }

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenPostPromocodeWithNegativeReduction_ThenShouldReceive400() {
        // Given : table vide
        PromocodeRequest request = createPromocodeRequest(PROMOCODE_NAME, (float) -100, START_DATE, END_DATE);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/promocodes", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Reduction negative");
    }

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenPostPromocodeWithNoName_ThenShouldReceive400() {
        // Given : table vide
        PromocodeRequest request = createPromocodeRequest(null, PROMOCODE_REDUCTION, START_DATE, END_DATE);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/promocodes", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("le promocode doit avoir un nom");
    }

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenPostPromocodeWithStartDateAfterEndDate_ThenShouldReceive400() {
        // Given : table vide
        PromocodeRequest request = createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, END_DATE, START_DATE);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/promocodes", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("les dates sont invalide");
    }

    // ==================== PUT /api/promocodes/{id} ====================

    @Test
    void test_GivenDatabaseHavePromocode_WhenPutPromocodeValide_ThenShouldReceivePromocode() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        PromocodeRequest updateRequest = createPromocodeRequest("UPDATED", 20F, START_DATE, END_DATE);
        ResponseEntity<PromocodeResponse> response = restTemplate.exchange(
                "/api/promocodes/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                PromocodeResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("UPDATED");
        assertThat(response.getBody().getReduction()).isEqualTo(20F);
        assertThat(response.getBody().getStartDate()).isEqualTo(START_DATE);
        assertThat(response.getBody().getEndDate()).isEqualTo(END_DATE);
    }

    @Test
    void test_GivenDatabaseHaveNoPromocode_WhenPutPromocodeNotValideId_ThenShouldReceive404() {
        // Given : table vide

        // When
        PromocodeRequest updateRequest = createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/promocodes/99999",
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void test_GivenDatabaseHavePromocode_WhenPutPromocodeWithNoName_ThenShouldReceive400() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        PromocodeRequest updateRequest = createPromocodeRequest(null, PROMOCODE_REDUCTION, START_DATE, END_DATE);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/promocodes/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("le promocode doit avoir un nom");
    }

    @Test
    void test_GivenDatabaseHavePromocode_WhenPutPromocodeWithReductionNegative_ThenShouldReceive400() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        PromocodeRequest updateRequest = createPromocodeRequest(PROMOCODE_NAME, (float) -10, START_DATE, END_DATE);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/promocodes/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Reduction negative");
    }

    @Test
    void test_GivenDatabaseHavePromocode_WhenPutPromocodeWithNoDate_ThenShouldReceive400() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        PromocodeRequest updateRequest = createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, null, END_DATE);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/promocodes/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("les dates sont invalide");
    }

    @Test
    void test_GivenDatabaseHavePromocode_WhenPutPromocodeWithInvalideDate_ThenShouldReceive400() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        PromocodeRequest updateRequest = createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, END_DATE, START_DATE);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/promocodes/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("les dates sont invalide");
    }

    // ==================== GET /api/promocodes/name/{name} ====================

    @Test
    void test_GivenDatabaseHavePromocode_WhenGetPromocodeByName_ThenSouldReturnPromocode() {
        // Given
        restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);

        // When
        ResponseEntity<PromocodeResponse> response = restTemplate.getForEntity(
                "/api/promocodes/name/" + PROMOCODE_NAME, PromocodeResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo(PROMOCODE_NAME);
        assertThat(response.getBody().getReduction()).isEqualTo(PROMOCODE_REDUCTION);
        assertThat(response.getBody().getStartDate()).isEqualTo(START_DATE);
        assertThat(response.getBody().getEndDate()).isEqualTo(END_DATE);
    }

    @Test
    void test_GivenDatabaseHavePromocode_WhenGetPromocodeByNameUnknown_ThenSouldReturn404() {
        // Given
        restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/promocodes/name/UNKNOWN", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("UNKNOWN");
    }

    // ==================== DELETE /api/promocodes/{id} ====================

    @Test
    void test_GivenDatabaseHavePromocode_WhenDeletePromocode_ThenShouldReceive200() {
        // Given
        ResponseEntity<PromocodeResponse> created = restTemplate.postForEntity("/api/promocodes",
                createPromocodeRequest(PROMOCODE_NAME, PROMOCODE_REDUCTION, START_DATE, END_DATE),
                PromocodeResponse.class);
        int id = created.getBody().getId();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/promocodes/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenDatabaseHavePromocode_WhenPutPromocodeWithInvalideDate_ThenShouldReceive404() {
        // Given : table vide (cleared in @BeforeEach)

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/promocodes/99999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("99999");
    }

}

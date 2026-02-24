package com.hotelArtichaut.back.RestAdapter;


import com.hotelArtichaut.back.adapter.in.web.promocode.PromocodeRequest;
import com.hotelArtichaut.back.adapter.in.web.promocode.PromocodeResponse;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeSpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;


import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureTestRestTemplate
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


}

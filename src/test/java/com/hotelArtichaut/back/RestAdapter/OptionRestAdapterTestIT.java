package com.hotelArtichaut.back.RestAdapter;


import com.hotelArtichaut.back.adapter.in.web.option.OptionRequest;
import com.hotelArtichaut.back.adapter.in.web.option.OptionResponse;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionSpringDataRepository;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class OptionRestAdapterTestIT {

    private static final int PRICE_OPTION_1 = 10;
    private static final int PRICE_OPTION_INVALIDE = -1;
    private static final String OPTION_NAME_1 = "PRICE_NAME_1";
    private static final String OPTION_NAME_2 = "UPDATED_NAME";
    private static final String PRICE_MODE_STRING = "PER_NIGHT";
    private static final String PRICE_MODE_INVALIDE_STRING = "INVALIDE";

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OptionSpringDataRepository optionSpringDataRepository;

    @BeforeEach
    void setUp() {
        optionSpringDataRepository.deleteAll();
    }

    private OptionRequest createOptionRequest(int priceOption, String nameOption, String priceMode) {
        OptionRequest request = new OptionRequest();
        request.setNameOption(nameOption);
        request.setPriceOption(priceOption);
        request.setPriceMode(priceMode);
        return request;
    }

    // ==================== GET /api/options ====================

    @Test
    void test_GivenDatabaseHaveOption_WhenGetAllOption_ThenShouldReceiveOption() {
        // Given
        restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);

        // When
        ResponseEntity<OptionResponse[]> response = restTemplate.getForEntity(
                "/api/options", OptionResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getNameOption()).isEqualTo(OPTION_NAME_1);
        assertThat(response.getBody()[0].getPriceMode()).isEqualTo(PRICE_MODE_STRING);
        assertThat(response.getBody()[0].getPriceOption()).isEqualTo(PRICE_OPTION_1);
    }

    @Test
    void test_GivenDatabaseHaveNoOption_WhenGetAllOption_ThenShouldReceiveArryEmpty() {
        // Given

        // When
        ResponseEntity<OptionResponse[]> response = restTemplate.getForEntity(
                "/api/options", OptionResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ==================== POST /api/options ====================

    @Test
    void test_GivenDatabaseHaveNoOption_WhenPostValideOption_ThenShouldReceiveOption() {
        // Given : table vide
        OptionRequest request = createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING);

        // When
        ResponseEntity<OptionResponse> response = restTemplate.postForEntity(
                "/api/options", request, OptionResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getNameOption()).isEqualTo(OPTION_NAME_1);
        assertThat(response.getBody().getPriceMode()).isEqualTo(PRICE_MODE_STRING);
        assertThat(response.getBody().getPriceOption()).isEqualTo(PRICE_OPTION_1);
    }

    @Test
    void test_WhenPostOptionWithInvalidePriceMode_ThenShouldReceive400() {
        // Given : table vide
        OptionRequest request = createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_INVALIDE_STRING);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/options", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Price mode invalide");
    }

    @Test
    void test_WhenPostOptionWithInvalidePrice_ThenShouldReceive400() {
        // Given : table vide
        OptionRequest request = createOptionRequest(PRICE_OPTION_INVALIDE, OPTION_NAME_1, PRICE_MODE_STRING);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/options", request, String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("négatif");
    }

    // ==================== PUT /api/options/{id} ====================

    @Test
    void test_GivenDataBaseHaveOption_WhenPutOptionWithValideInputType_ThenShouldReturnOption() {
        // Given
        ResponseEntity<OptionResponse> created = restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        OptionRequest updateRequest = createOptionRequest(20, OPTION_NAME_2, PRICE_MODE_STRING);
        ResponseEntity<OptionResponse> response = restTemplate.exchange(
                "/api/options/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                OptionResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getNameOption()).isEqualTo(OPTION_NAME_2);
        assertThat(response.getBody().getPriceOption()).isEqualTo(20);
        assertThat(response.getBody().getPriceMode()).isEqualTo(PRICE_MODE_STRING);
    }

    @Test
    void test_GivenDataBaseHaveOption_WhenPutOptionWithInValideInputType_ThenShouldReturn400() {
        // Given
        ResponseEntity<OptionResponse> created = restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        OptionRequest updateRequest = createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_INVALIDE_STRING);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/options/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Price mode invalide");
    }

    @Test
    void test_GivenDataBaseHaveOption_WhenPutOptionWithInValidePrice_ThenShouldReturn400() {
        // Given
        ResponseEntity<OptionResponse> created = restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        OptionRequest updateRequest = createOptionRequest(PRICE_OPTION_INVALIDE, OPTION_NAME_1, PRICE_MODE_STRING);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/options/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("négatif");
    }

    // ==================== GET /api/options/{id} ====================

    @Test
    void test_GivenDataBaseHaveOption_WhenGetOptionById_ThenShouldReturnOption() {
        // Given
        ResponseEntity<OptionResponse> created = restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<OptionResponse> response = restTemplate.getForEntity(
                "/api/options/" + id, OptionResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getNameOption()).isEqualTo(OPTION_NAME_1);
        assertThat(response.getBody().getPriceOption()).isEqualTo(PRICE_OPTION_1);
        assertThat(response.getBody().getPriceMode()).isEqualTo(PRICE_MODE_STRING);
    }

    @Test
    void test_GivenDataBaseHaveOption_WhenGetOptionByUnknownId_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/options/999", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== GET /api/options/search ====================

    @Test
    void test_GivenDataBaseHaveOption_WhenGetOptionByName_ThenShouldReturnOption() {
        // Given
        restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);

        // When
        ResponseEntity<OptionResponse[]> response = restTemplate.getForEntity(
                "/api/options/search?name=" + OPTION_NAME_1, OptionResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].getNameOption()).isEqualTo(OPTION_NAME_1);
        assertThat(response.getBody()[0].getPriceOption()).isEqualTo(PRICE_OPTION_1);
        assertThat(response.getBody()[0].getPriceMode()).isEqualTo(PRICE_MODE_STRING);
    }

    @Test
    void test_GivenDataBaseHaveOption_WhenGetOptionByUnknownName_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/options/search?name=INCONNU", String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("INCONNU");
    }

    // ==================== DELETE /api/options/{id} ====================

    @Test
    void test_GivenDataBaseHaveOption_WhenDeleteOption_ThenShouldReturn200() {
        // Given
        ResponseEntity<OptionResponse> created = restTemplate.postForEntity("/api/options",
                createOptionRequest(PRICE_OPTION_1, OPTION_NAME_1, PRICE_MODE_STRING),
                OptionResponse.class);
        assert created.getBody() != null;
        int id = created.getBody().getId();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/options/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenDataBaseHaveNoOption_WhenDeleteOption_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/options/999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}

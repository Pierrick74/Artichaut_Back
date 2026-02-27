package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.news.NewsRequest;
import com.hotelArtichaut.back.adapter.in.web.news.NewsResponse;
import com.hotelArtichaut.back.adapter.in.web.news.PublishRequest;
import com.hotelArtichaut.back.adapter.out.persistence.repository.news.NewsSpringDataRepository;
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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class NewsRestAdapterTestIT {

    private static final String NEWS_TITLE = "Titre de test";
    private static final String NEWS_TEXT = "Contenu de la news de test";
    private static final LocalDate PUBLICATION_DATE = LocalDate.of(2024, 6, 1);

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private NewsSpringDataRepository newsSpringDataRepository;

    @BeforeEach
    void setUp() {
        newsSpringDataRepository.deleteAll();
    }

    private NewsRequest createNewsRequest(String title, String text, LocalDate publicationDate, Boolean isPublished) {
        NewsRequest request = new NewsRequest();
        request.setNewsTitle(title);
        request.setNewsText(text);
        request.setPublicationDate(publicationDate);
        request.setIsPublished(isPublished);
        return request;
    }

    // ==================== GET /api/news ====================

    @Test
    void test_GivenDatabaseIsEmpty_WhenGetAllNews_ThenShouldReturnEmptyList() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        ResponseEntity<NewsResponse[]> response = restTemplate.getForEntity("/api/news", NewsResponse[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void test_GivenDatabaseHasNews_WhenGetAllNews_ThenShouldReturnAllNews() {
        // Given
        restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);
        restTemplate.postForEntity("/api/news",
                createNewsRequest("Deuxième news", "Autre contenu", PUBLICATION_DATE, true),
                NewsResponse.class);

        // When
        ResponseEntity<NewsResponse[]> response = restTemplate.getForEntity("/api/news", NewsResponse[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    // ==================== GET /api/news/{id} ====================

    @Test
    void test_GivenDatabaseHasNews_WhenGetNewsById_ThenShouldReturnNews() {
        // Given
        ResponseEntity<NewsResponse> created = restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);
        int id = created.getBody().getId();

        // When
        ResponseEntity<NewsResponse> response = restTemplate.getForEntity("/api/news/" + id, NewsResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getNewsTitle()).isEqualTo(NEWS_TITLE);
        assertThat(response.getBody().getNewsText()).isEqualTo(NEWS_TEXT);
        assertThat(response.getBody().getIsPublished()).isFalse();
    }

    @Test
    void test_GivenDatabaseIsEmpty_WhenGetNewsByUnknownId_ThenShouldReturn404() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        ResponseEntity<String> response = restTemplate.getForEntity("/api/news/99999", String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("99999");
    }

    // ==================== GET /api/news/title/{title} ====================

    @Test
    void test_GivenDatabaseHasNews_WhenGetNewsByTitle_ThenShouldReturnNews() {
        // Given
        restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);

        // When
        ResponseEntity<NewsResponse> response = restTemplate.getForEntity(
                "/api/news/title/" + NEWS_TITLE, NewsResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getNewsTitle()).isEqualTo(NEWS_TITLE);
        assertThat(response.getBody().getNewsText()).isEqualTo(NEWS_TEXT);
    }

    @Test
    void test_GivenDatabaseHasNews_WhenGetNewsByUnknownTitle_ThenShouldReturn404() {
        // Given
        restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);

        // When
        ResponseEntity<String> response = restTemplate.getForEntity("/api/news/title/INCONNU", String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("INCONNU");
    }

    // ==================== POST /api/news ====================

    @Test
    void test_GivenDatabaseIsEmpty_WhenPostValidNews_ThenShouldReturnCreatedNews() {
        // Given
        NewsRequest request = createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false);

        // When
        ResponseEntity<NewsResponse> response = restTemplate.postForEntity("/api/news", request, NewsResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getNewsTitle()).isEqualTo(NEWS_TITLE);
        assertThat(response.getBody().getNewsText()).isEqualTo(NEWS_TEXT);
        assertThat(response.getBody().getPublicationDate()).isEqualTo(PUBLICATION_DATE);
        assertThat(response.getBody().getIsPublished()).isFalse();
    }

    @Test
    void test_GivenDatabaseHasNews_WhenPostNewsWithDuplicateTitle_ThenShouldReturn409() {
        // Given
        restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, "Autre texte", PUBLICATION_DATE, false),
                String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).contains(NEWS_TITLE);
    }

    // ==================== PUT /api/news/{id} ====================

    @Test
    void test_GivenDatabaseHasNews_WhenPutValidNews_ThenShouldReturnUpdatedNews() {
        // Given
        ResponseEntity<NewsResponse> created = restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);
        int id = created.getBody().getId();

        // When
        NewsRequest updateRequest = createNewsRequest("Titre modifié", "Texte modifié", PUBLICATION_DATE, true);
        ResponseEntity<NewsResponse> response = restTemplate.exchange(
                "/api/news/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                NewsResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
        assertThat(response.getBody().getNewsTitle()).isEqualTo("Titre modifié");
        assertThat(response.getBody().getNewsText()).isEqualTo("Texte modifié");
        assertThat(response.getBody().getIsPublished()).isTrue();
    }

    @Test
    void test_GivenDatabaseHasTwoNews_WhenPutNewsWithAlreadyExistingTitle_ThenShouldReturn409() {
        // Given
        restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);
        ResponseEntity<NewsResponse> second = restTemplate.postForEntity("/api/news",
                createNewsRequest("Deuxième news", "Autre texte", PUBLICATION_DATE, false),
                NewsResponse.class);
        int secondId = second.getBody().getId();

        // When
        NewsRequest updateRequest = createNewsRequest(NEWS_TITLE, "Texte modifié", PUBLICATION_DATE, false);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/news/" + secondId,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).contains(NEWS_TITLE);
    }

    @Test
    void test_GivenDatabaseIsEmpty_WhenPutNewsWithUnknownId_ThenShouldReturn404() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        NewsRequest updateRequest = createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/news/99999",
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("99999");
    }

    // ==================== PATCH /api/news/{id}/publish ====================

    @Test
    void test_GivenDatabaseHasUnpublishedNews_WhenPatchPublishTrue_ThenShouldBePublishedWithTodayDate() {
        // Given
        ResponseEntity<NewsResponse> created = restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, null, false),
                NewsResponse.class);
        int id = created.getBody().getId();

        // When
        PublishRequest publishRequest = new PublishRequest(true);
        ResponseEntity<NewsResponse> response = restTemplate.exchange(
                "/api/news/" + id + "/publish",
                HttpMethod.PATCH,
                new HttpEntity<>(publishRequest),
                NewsResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIsPublished()).isTrue();
        assertThat(response.getBody().getPublicationDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void test_GivenDatabaseHasPublishedNews_WhenPatchPublishFalse_ThenShouldBeUnpublished() {
        // Given
        ResponseEntity<NewsResponse> created = restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, true),
                NewsResponse.class);
        int id = created.getBody().getId();

        // When
        PublishRequest publishRequest = new PublishRequest(false);
        ResponseEntity<NewsResponse> response = restTemplate.exchange(
                "/api/news/" + id + "/publish",
                HttpMethod.PATCH,
                new HttpEntity<>(publishRequest),
                NewsResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIsPublished()).isFalse();
    }

    @Test
    void test_GivenDatabaseIsEmpty_WhenPatchPublishWithUnknownId_ThenShouldReturn404() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        PublishRequest publishRequest = new PublishRequest(true);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/news/99999/publish",
                HttpMethod.PATCH,
                new HttpEntity<>(publishRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("99999");
    }

    // ==================== DELETE /api/news/{id} ====================

    @Test
    void test_GivenDatabaseHasNews_WhenDeleteById_ThenShouldReturn204() {
        // Given
        ResponseEntity<NewsResponse> created = restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);
        int id = created.getBody().getId();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/news/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenDatabaseIsEmpty_WhenDeleteByUnknownId_ThenShouldReturn404() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/news/99999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("99999");
    }

    // ==================== DELETE /api/news/title/{title} ====================

    @Test
    void test_GivenDatabaseHasNews_WhenDeleteByTitle_ThenShouldReturn204() {
        // Given
        restTemplate.postForEntity("/api/news",
                createNewsRequest(NEWS_TITLE, NEWS_TEXT, PUBLICATION_DATE, false),
                NewsResponse.class);

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/news/title/" + NEWS_TITLE,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenDatabaseIsEmpty_WhenDeleteByUnknownTitle_ThenShouldReturn404() {
        // Given - database is empty (cleared in @BeforeEach)

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/news/title/INCONNU",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("INCONNU");
    }
}
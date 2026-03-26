package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.adress.Adress;
import com.hotelArtichaut.back.adapter.in.web.client.ClientRequest;
import com.hotelArtichaut.back.adapter.in.web.client.ClientResponse;
import com.hotelArtichaut.back.adapter.in.web.user.UserRequest;
import com.hotelArtichaut.back.adapter.in.web.user.UserResponse;
import com.hotelArtichaut.back.adapter.out.persistence.repository.adress.AdressSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserSpringDataRepository;
import com.hotelArtichaut.back.domain.model.GenderClient;
import com.hotelArtichaut.back.domain.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

import com.hotelArtichaut.back.config.TestSecurityConfiguration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class ClientRestAdapterTestIT {

    private static final String USER_NAME_1 = "Jean";
    private static final String USER_SURNAME_1 = "Dupont";
    private static final String USER_EMAIL_1 = "jean.dupont@test.com";
    private static final String USER_PASSWORD_1 = "password123";

    private static final String USER_NAME_2 = "Marie";
    private static final String USER_SURNAME_2 = "Martin";
    private static final String USER_EMAIL_2 = "marie.martin@test.com";
    private static final String USER_PASSWORD_2 = "password456";

    private static final LocalDate BIRTHDAY_1 = LocalDate.of(1995, 5, 10);
    private static final LocalDate BIRTHDAY_2 = LocalDate.of(1998, 8, 20);
    private static final Integer PHONE_1 = 123456789;
    private static final Integer PHONE_2 = 987654321;
    private static final String REVIEW_TITLE_1 = "Super séjour";
    private static final String REVIEW_TEXT_1 = "Très satisfait";
    private static final Integer REVIEW_NOTE_1 = 5;
    private static final Integer NB_BOOKING_1 = 2;
    private static final LocalDate GDPR_DATE_1 = LocalDate.of(2024, 1, 1);
    private static final LocalDate RETENTION_DATE_1 = LocalDate.of(2025, 1, 1);
    private static final LocalDate REVIEW_CREATED_AT_1 = LocalDate.of(2024, 2, 1);

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ClientSpringDataRepository clientSpringDataRepository;

    @Autowired
    private UserSpringDataRepository userSpringDataRepository;

    @Autowired
    private AdressSpringDataRepository adressSpringDataRepository;

    @BeforeEach
    void setUp() {
        clientSpringDataRepository.deleteAllInBatch();
        adressSpringDataRepository.deleteAllInBatch();
        userSpringDataRepository.deleteAllInBatch();
    }
    Adress adress = new Adress("1 rue de Paris", "Paris", "75000", "France");

    private UserRequest createUserRequest(String name, String surname, String email, String password) {
        UserRequest request = new UserRequest();
        request.setNameUser(name);
        request.setSurnameUser(surname);
        request.setEmailUser(email);
        request.setPasswordUser(password);
        request.setUserRole(UserRole.CLIENT);
        return request;
    }

    private int createUser(String name, String surname, String email, String password) {
        ResponseEntity<UserResponse> response = restTemplate.postForEntity(
                "/api/users",
                createUserRequest(name, surname, email, password),
                UserResponse.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        return response.getBody().getIdUser();
    }

    private ClientRequest createClientRequest(int idUser,
                                              LocalDate birthday,
                                              Integer phoneNumber,
                                              String reviewTitle,
                                              String reviewText,
                                              Integer reviewNote,
                                              Integer nbBooking,
                                              LocalDate gdprDate,
                                              LocalDate retentionDate,
                                              boolean anonymized,
                                              LocalDate reviewCreatedAt,
                                              boolean reviewPublished,
                                              GenderClient gender) {
        ClientRequest request = new ClientRequest();
        request.setIdUser(idUser);
        request.setBirthdayClient(birthday);
        request.setPersonalAdressClient(adress);
        request.setProfessionalAdressClient(null);
        request.setPhoneNumberClient(phoneNumber);
        request.setReviewTitleClient(reviewTitle);
        request.setReviewTextClient(reviewText);
        request.setReviewNoteClient(reviewNote);
        request.setNbBookingClient(nbBooking);
        request.setGdprConsentDateClient(gdprDate);
        request.setDataRetentionLimitClient(retentionDate);
        request.setAnonymizedClient(anonymized);
        request.setReviewCreatedAtClient(reviewCreatedAt);
        request.setReviewIsPublishedClient(reviewPublished);
        request.setGenderClient(gender);
        return request;
    }

    // ==================== GET /api/clients ====================

    @Test
    void test_GivenDatabaseHaveClient_WhenGetAllClients_ThenShouldReceiveOneClient() {
        // Given
        int userId = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);

        restTemplate.postForEntity(
                "/api/clients",
                createClientRequest(
                        userId,
                        BIRTHDAY_1,
                        PHONE_1,
                        REVIEW_TITLE_1,
                        REVIEW_TEXT_1,
                        REVIEW_NOTE_1,
                        NB_BOOKING_1,
                        GDPR_DATE_1,
                        RETENTION_DATE_1,
                        false,
                        REVIEW_CREATED_AT_1,
                        true,
                        GenderClient.M
                ),
                ClientResponse.class
        );

        // When
        ResponseEntity<ClientResponse[]> createdClient = restTemplate.getForEntity(
                "/api/clients",
                ClientResponse[].class
        );

        // Then
        assertThat(createdClient.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createdClient.getBody()).isNotNull();
        assertThat(createdClient.getBody()).hasSize(1);
        assertThat(createdClient.getBody()[0].getIdUser()).isEqualTo(userId);
        assertThat(createdClient.getBody()[0].getBirthdayClient()).isEqualTo(BIRTHDAY_1);
        assertThat(createdClient.getBody()[0].getPhoneNumberClient()).isEqualTo(PHONE_1);
    }

    @Test
    void test_GivenNoClientInDatabase_WhenGetAllClients_ThenShouldReturnArrayEmpty() {
        // Given : table vide

        // When
        ResponseEntity<ClientResponse[]> response = restTemplate.getForEntity(
                "/api/clients",
                ClientResponse[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ==================== GET /api/clients/{id} ====================

    @Test
    void test_GivenHaveClientInDatabase_WhenGetOneClient_ThenShouldReturnTheClient() {
        // Given
        int userId = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);

        ResponseEntity<ClientResponse> created = restTemplate.postForEntity(
                "/api/clients",
                createClientRequest(
                        userId,
                        BIRTHDAY_1,
                        PHONE_1,
                        REVIEW_TITLE_1,
                        REVIEW_TEXT_1,
                        REVIEW_NOTE_1,
                        NB_BOOKING_1,
                        GDPR_DATE_1,
                        RETENTION_DATE_1,
                        false,
                        REVIEW_CREATED_AT_1,
                        true,
                        GenderClient.M
                ),
                ClientResponse.class
        );

        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdClient();

        // When
        ResponseEntity<ClientResponse> response = restTemplate.getForEntity(
                "/api/clients/" + id,
                ClientResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdClient()).isEqualTo(id);
        assertThat(response.getBody().getIdUser()).isEqualTo(userId);
        assertThat(response.getBody().getBirthdayClient()).isEqualTo(BIRTHDAY_1);
        assertThat(response.getBody().getPhoneNumberClient()).isEqualTo(PHONE_1);
    }

    @Test
    void test_GivenHaveNoClientInDatabase_WhenGetOneClient_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/clients/999",
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== POST /api/clients ====================

    @Test
    void test_GivenNoClientInDatabase_WhenPostClient_ThenShouldReturnInputClient() {
        // Given
        int userId = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);

        ClientRequest request = createClientRequest(
                userId,
                BIRTHDAY_1,
                PHONE_1,
                REVIEW_TITLE_1,
                REVIEW_TEXT_1,
                REVIEW_NOTE_1,
                NB_BOOKING_1,
                GDPR_DATE_1,
                RETENTION_DATE_1,
                false,
                REVIEW_CREATED_AT_1,
                true,
                GenderClient.M
        );

        // When
        ResponseEntity<ClientResponse> response = restTemplate.postForEntity(
                "/api/clients",
                request,
                ClientResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdUser()).isEqualTo(userId);
        assertThat(response.getBody().getBirthdayClient()).isEqualTo(BIRTHDAY_1);
        assertThat(response.getBody().getPhoneNumberClient()).isEqualTo(PHONE_1);
        assertThat(response.getBody().getReviewTitleClient()).isEqualTo(REVIEW_TITLE_1);
        assertThat(response.getBody().getReviewTextClient()).isEqualTo(REVIEW_TEXT_1);
        assertThat(response.getBody().getReviewNoteClient()).isEqualTo(REVIEW_NOTE_1);
        assertThat(response.getBody().getNbBookingClient()).isEqualTo(NB_BOOKING_1);
        assertThat(response.getBody().getGdprConsentDateClient()).isEqualTo(GDPR_DATE_1);
        assertThat(response.getBody().getDataRetentionLimitClient()).isEqualTo(RETENTION_DATE_1);
        assertThat(response.getBody().isAnonymizedClient()).isFalse();
        assertThat(response.getBody().getReviewCreatedAtClient()).isEqualTo(REVIEW_CREATED_AT_1);
        assertThat(response.getBody().isReviewIsPublishedClient()).isTrue();
        assertThat(response.getBody().getGenderClient()).isEqualTo(GenderClient.M);
    }

    @Disabled("À activer si le service renvoie une erreur métier explicite quand le user n'existe pas")
    @Test
    void test_GivenUnknownUser_WhenPostClient_ThenShouldReturn404Or400() {
        // Given : user inexistant
        ClientRequest request = createClientRequest(
                999,
                BIRTHDAY_1,
                PHONE_1,
                REVIEW_TITLE_1,
                REVIEW_TEXT_1,
                REVIEW_NOTE_1,
                NB_BOOKING_1,
                GDPR_DATE_1,
                RETENTION_DATE_1,
                false,
                REVIEW_CREATED_AT_1,
                true,
                GenderClient.M
        );

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/clients",
                request,
                String.class
        );

        // Then
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    void test_GivenHaveClientInDatabase_WhenPostClientWithSameUser_ThenShouldReturn4xx() {
        // Given
        int userId = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);

        ClientRequest request = createClientRequest(
                userId,
                BIRTHDAY_1,
                PHONE_1,
                REVIEW_TITLE_1,
                REVIEW_TEXT_1,
                REVIEW_NOTE_1,
                NB_BOOKING_1,
                GDPR_DATE_1,
                RETENTION_DATE_1,
                false,
                REVIEW_CREATED_AT_1,
                true,
                GenderClient.M
        );

        restTemplate.postForEntity("/api/clients", request, ClientResponse.class);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/clients",
                request,
                String.class
        );

        // Then
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    // ==================== PUT /api/clients/{id} ====================

    @Test
    void test_GivenHaveClientInDatabase_WhenUpdateClient_ThenShouldReturnClientUpdated() {
        // Given
        int userId1 = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);
        int userId2 = createUser(USER_NAME_2, USER_SURNAME_2, USER_EMAIL_2, USER_PASSWORD_2);

        ResponseEntity<ClientResponse> created = restTemplate.postForEntity(
                "/api/clients",
                createClientRequest(
                        userId1,
                        BIRTHDAY_1,
                        PHONE_1,
                        REVIEW_TITLE_1,
                        REVIEW_TEXT_1,
                        REVIEW_NOTE_1,
                        NB_BOOKING_1,
                        GDPR_DATE_1,
                        RETENTION_DATE_1,
                        false,
                        REVIEW_CREATED_AT_1,
                        true,
                        GenderClient.M
                ),
                ClientResponse.class
        );

        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdClient();

        ClientRequest updateRequest = createClientRequest(
                userId2,
                BIRTHDAY_2,
                PHONE_2,
                "Avis modifié",
                "Texte modifié",
                4,
                5,
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2025, 3, 1),
                true,
                LocalDate.of(2024, 3, 15),
                false,
                GenderClient.F
        );

        // When
        ResponseEntity<ClientResponse> response = restTemplate.exchange(
                "/api/clients/" + id,
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                ClientResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdClient()).isEqualTo(id);
        assertThat(response.getBody().getIdUser()).isEqualTo(userId2);
        assertThat(response.getBody().getBirthdayClient()).isEqualTo(BIRTHDAY_2);
        assertThat(response.getBody().getPhoneNumberClient()).isEqualTo(PHONE_2);
        assertThat(response.getBody().getReviewTitleClient()).isEqualTo("Avis modifié");
        assertThat(response.getBody().getReviewTextClient()).isEqualTo("Texte modifié");
        assertThat(response.getBody().getReviewNoteClient()).isEqualTo(4);
        assertThat(response.getBody().getNbBookingClient()).isEqualTo(5);
        assertThat(response.getBody().isAnonymizedClient()).isTrue();
        assertThat(response.getBody().isReviewIsPublishedClient()).isFalse();
        assertThat(response.getBody().getGenderClient()).isEqualTo(GenderClient.F);
    }

    @Test
    void test_GivenHaveNoClientInDatabase_WhenUpdateClient_ThenShouldReturn404() {
        // Given
        int userId = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);

        ClientRequest updateRequest = createClientRequest(
                userId,
                BIRTHDAY_1,
                PHONE_1,
                REVIEW_TITLE_1,
                REVIEW_TEXT_1,
                REVIEW_NOTE_1,
                NB_BOOKING_1,
                GDPR_DATE_1,
                RETENTION_DATE_1,
                false,
                REVIEW_CREATED_AT_1,
                true,
                GenderClient.M
        );

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/clients/999",
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== DELETE /api/clients/{id} ====================

    @Test
    void test_GivenHaveClientInDatabase_WhenDeleteClient_ThenShouldReturn204() {
        // Given
        int userId = createUser(USER_NAME_1, USER_SURNAME_1, USER_EMAIL_1, USER_PASSWORD_1);

        ResponseEntity<ClientResponse> created = restTemplate.postForEntity(
                "/api/clients",
                createClientRequest(
                        userId,
                        BIRTHDAY_1,
                        PHONE_1,
                        REVIEW_TITLE_1,
                        REVIEW_TEXT_1,
                        REVIEW_NOTE_1,
                        NB_BOOKING_1,
                        GDPR_DATE_1,
                        RETENTION_DATE_1,
                        false,
                        REVIEW_CREATED_AT_1,
                        true,
                        GenderClient.M
                ),
                ClientResponse.class
        );

        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdClient();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/clients/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenHaveNoClientInDatabase_WhenDeleteClient_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/clients/999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
package com.hotelArtichaut.back.RestAdapter;

import com.hotelArtichaut.back.adapter.in.web.user.UserRequest;
import com.hotelArtichaut.back.adapter.in.web.user.UserResponse;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserSpringDataRepository;
import com.hotelArtichaut.back.domain.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

import com.hotelArtichaut.back.config.TestSecurityConfiguration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
public class UserRestAdapterTestIT {

    private static final String NAME_1 = "Jean";
    private static final String SURNAME_1 = "Dupont";
    private static final String EMAIL_1 = "jean.dupont@test.com";
    private static final String PASSWORD_1 = "password123";
    private static final UserRole ROLE_1 = UserRole.CLIENT;

    private static final String NAME_2 = "Marie";
    private static final String SURNAME_2 = "Martin";
    private static final String EMAIL_2 = "marie.martin@test.com";
    private static final String PASSWORD_2 = "password456";
    private static final UserRole ROLE_2 = UserRole.EMPLOYEE;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserSpringDataRepository userSpringDataRepository;

    @BeforeEach
    void setUp() {
        userSpringDataRepository.deleteAll();
    }

    private UserRequest createUserRequest(String name, String surname, String email, String password, UserRole role) {
        UserRequest request = new UserRequest();
        request.setNameUser(name);
        request.setSurnameUser(surname);
        request.setEmailUser(email);
        request.setPasswordUser(password);
        request.setUserRole(role);
        return request;
    }

    // ==================== GET /api/users ====================

    @Test
    void test_GivenDatabaseHaveUser_WhenGetAllUsers_ThenShouldReceiveOneUser() {
        // Given
        restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1),
                UserResponse.class
        );

        // When
        ResponseEntity<List<UserResponse>> response = restTemplate.exchange(
                "/api/users",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UserResponse>>() {}
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getNameUser()).isEqualTo(NAME_1);
        assertThat(response.getBody().get(0).getSurnameUser()).isEqualTo(SURNAME_1);
        assertThat(response.getBody().get(0).getEmailUser()).isEqualTo(EMAIL_1);
        assertThat(response.getBody().get(0).getUserRole()).isEqualTo(ROLE_1);
    }

    @Test
    void test_GivenNoUserInDatabase_WhenGetAllUsers_ThenShouldReturnEmptyList() {
        // Given : table vide

        // When
        ResponseEntity<List<UserResponse>> response = restTemplate.exchange(
                "/api/users",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UserResponse>>() {}
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ==================== GET /api/users/{id} ====================

    @Test
    void test_GivenHaveUserInDatabase_WhenGetOneUser_ThenShouldReturnUser() {
        // Given
        ResponseEntity<UserResponse> created = restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1),
                UserResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdUser();

        // When
        ResponseEntity<UserResponse> response = restTemplate.getForEntity(
                "/api/users/" + id,
                UserResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdUser()).isEqualTo(id);
        assertThat(response.getBody().getNameUser()).isEqualTo(NAME_1);
        assertThat(response.getBody().getSurnameUser()).isEqualTo(SURNAME_1);
        assertThat(response.getBody().getEmailUser()).isEqualTo(EMAIL_1);
        assertThat(response.getBody().getUserRole()).isEqualTo(ROLE_1);
    }

    @Test
    void test_GivenHaveNoUserInDatabase_WhenGetOneUser_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/users/999",
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== POST /api/users ====================

    @Test
    void test_GivenNoUserInDatabase_WhenPostUser_ThenShouldReturnCreatedUser() {
        // Given
        UserRequest request = createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1);

        // When
        ResponseEntity<UserResponse> response = restTemplate.postForEntity(
                "/api/users",
                request,
                UserResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdUser()).isPositive();
        assertThat(response.getBody().getNameUser()).isEqualTo(NAME_1);
        assertThat(response.getBody().getSurnameUser()).isEqualTo(SURNAME_1);
        assertThat(response.getBody().getEmailUser()).isEqualTo(EMAIL_1);
        assertThat(response.getBody().getUserRole()).isEqualTo(ROLE_1);


    }

    @Disabled("À activer si une règle d'unicité email existe côté service")
    @Test
    void test_GivenHaveUserInDatabase_WhenPostUserWithSameEmail_ThenShouldReturn400() {
        // Given
        restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1),
                UserResponse.class
        );

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_2, SURNAME_2, EMAIL_1, PASSWORD_2, ROLE_2),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ==================== PUT /api/users/{id} ====================

    @Test
    void test_GivenHaveUserInDatabase_WhenUpdateUser_ThenShouldReturnUpdatedUser() {
        // Given
        ResponseEntity<UserResponse> created = restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1),
                UserResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdUser();

        UserRequest updateRequest = createUserRequest(NAME_2, SURNAME_2, EMAIL_2, PASSWORD_2, ROLE_2);

        // When
        ResponseEntity<UserResponse> response = restTemplate.exchange(
                "/api/users/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                UserResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdUser()).isEqualTo(id);
        assertThat(response.getBody().getNameUser()).isEqualTo(NAME_2);
        assertThat(response.getBody().getSurnameUser()).isEqualTo(SURNAME_2);
        assertThat(response.getBody().getEmailUser()).isEqualTo(EMAIL_2);
        assertThat(response.getBody().getUserRole()).isEqualTo(ROLE_2);
    }

    @Test
    void test_GivenHaveNoUserInDatabase_WhenUpdateUser_ThenShouldReturn404() {
        // Given
        UserRequest updateRequest = createUserRequest(NAME_2, SURNAME_2, EMAIL_2, PASSWORD_2, ROLE_2);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/users/999",
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== PUT /api/users/role/{id} ====================

    @Test
    void test_GivenHaveUserInDatabase_WhenUpdateUserRole_ThenShouldReturnUpdatedUser() {
        // Given
        ResponseEntity<UserResponse> created = restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1),
                UserResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdUser();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UserRole> requestEntity = new HttpEntity<>(UserRole.ADMIN, headers);

        // When
        ResponseEntity<UserResponse> response = restTemplate.exchange(
                "/api/users/role/" + id,
                HttpMethod.PUT,
                requestEntity,
                UserResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIdUser()).isEqualTo(id);
        assertThat(response.getBody().getUserRole()).isEqualTo(UserRole.ADMIN);
        assertThat(response.getBody().getNameUser()).isEqualTo(NAME_1);
        assertThat(response.getBody().getSurnameUser()).isEqualTo(SURNAME_1);
        assertThat(response.getBody().getEmailUser()).isEqualTo(EMAIL_1);
    }

    @Test
    void test_GivenHaveNoUserInDatabase_WhenUpdateUserRole_ThenShouldReturn404() {
        // Given
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UserRole> requestEntity = new HttpEntity<>(UserRole.ADMIN, headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/users/role/999",
                HttpMethod.PUT,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ==================== DELETE /api/users/{id} ====================

    @Test
    void test_GivenHaveUserInDatabase_WhenDeleteUser_ThenShouldReturn204() {
        // Given
        ResponseEntity<UserResponse> created = restTemplate.postForEntity(
                "/api/users",
                createUserRequest(NAME_1, SURNAME_1, EMAIL_1, PASSWORD_1, ROLE_1),
                UserResponse.class
        );
        assertThat(created.getBody()).isNotNull();
        int id = created.getBody().getIdUser();

        // When
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/users/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void test_GivenHaveNoUserInDatabase_WhenDeleteUser_ThenShouldReturn404() {
        // Given : table vide

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/users/999",
                HttpMethod.DELETE,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
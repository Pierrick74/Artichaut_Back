package com.hotelArtichaut.back.RestAdapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelArtichaut.back.adapter.in.web.adapter.UserRestAdapter;
import com.hotelArtichaut.back.adapter.in.web.user.UserRequest;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import com.hotelArtichaut.back.domain.port.in.user.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.user.UserQueryUseCase;
import com.hotelArtichaut.back.infrastructure.security.JwtAuthenticationFilter;
import com.hotelArtichaut.back.infrastructure.security.JwtService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRestAdapter.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class UserRestAdapterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserCommandUseCase userCommandUseCase;

    @MockitoBean
    private UserQueryUseCase userQueryUseCase;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @Test
    public void testGetAllUsers() throws Exception {
        // Mock Data
        User user = new User();
        user.setIdUser(1);
        user.setNameUser("Jean");
        user.setSurnameUser("Dupont");
        user.setEmailUser("jean.dupont@test.com");
        user.setPasswordUser("password123");
        user.setUserRole(UserRole.CLIENT);

        List<User> users = Arrays.asList(user);

        // Mock the service method
        Mockito.when(userQueryUseCase.getAll()).thenReturn(users);

        // Perform GET request and verify response
        mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idUser", is(1)))
                .andExpect(jsonPath("$[0].nameUser", is("Jean")))
                .andExpect(jsonPath("$[0].surnameUser", is("Dupont")))
                .andExpect(jsonPath("$[0].emailUser", is("jean.dupont@test.com")))
                .andExpect(jsonPath("$[0].userRole", is("CLIENT")));
    }

    @Test
    public void testCreateUser() throws Exception {
        // Build the request DTO
        UserRequest request = new UserRequest();
        request.setNameUser("Jean");
        request.setSurnameUser("Dupont");
        request.setEmailUser("jean.dupont@test.com");
        request.setPasswordUser("password123");
        request.setUserRole(UserRole.CLIENT);

        // Build the domain object returned by the mock service
        User user = new User();
        user.setIdUser(1);
        user.setNameUser("Jean");
        user.setSurnameUser("Dupont");
        user.setEmailUser("jean.dupont@test.com");
        user.setPasswordUser("password123");
        user.setUserRole(UserRole.CLIENT);

        // Mock the service method
        Mockito.when(userCommandUseCase.create(any(User.class))).thenReturn(user);

        // Perform POST request and verify response
        mockMvc.perform(MockMvcRequestBuilders.post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUser", is(1)))
                .andExpect(jsonPath("$.nameUser", is("Jean")))
                .andExpect(jsonPath("$.surnameUser", is("Dupont")))
                .andExpect(jsonPath("$.emailUser", is("jean.dupont@test.com")))
                .andExpect(jsonPath("$.userRole", is("CLIENT")));
    }
}
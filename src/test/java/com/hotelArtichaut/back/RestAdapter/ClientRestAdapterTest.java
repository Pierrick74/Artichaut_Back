package com.hotelArtichaut.back.RestAdapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelArtichaut.back.adapter.in.web.adress.Adress;
import com.hotelArtichaut.back.adapter.in.web.adapter.ClientRestAdapter;
import com.hotelArtichaut.back.adapter.in.web.client.ClientRequest;
import com.hotelArtichaut.back.domain.model.Client;
import com.hotelArtichaut.back.domain.model.GenderClient;
import com.hotelArtichaut.back.domain.port.in.client.ClientCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.client.ClientQueryUseCase;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClientRestAdapter.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class ClientRestAdapterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClientCommandUseCase clientCommandUseCase;

    @MockitoBean
    private ClientQueryUseCase clientQueryUseCase;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @Test
    public void testGetAllClients() throws Exception {
        // Mock Data
        Client client = new Client();
        client.setIdClient(1);
        client.setIdUser(1);
        client.setBirthdayClient(LocalDate.of(2000, 1, 1));
        client.setPersonalAdressClient(new Adress("75001", "1 rue de Paris", "Paris", "France"));
        client.setProfessionalAdressClient(new Adress("69001", "2 rue de Lyon", "Lyon", "France"));
        client.setPhoneNumberClient(123456789);
        client.setReviewTitleClient("Super séjour");
        client.setReviewTextClient("Très bon service");
        client.setReviewNoteClient(5);
        client.setNbBookingClient(2);
        client.setGdprConsentDateClient(LocalDate.of(2024, 1, 1));
        client.setDataRetentionLimitClient(LocalDate.of(2025, 1, 1));
        client.setAnonymizedClient(false);
        client.setReviewCreatedAtClient(LocalDate.of(2024, 2, 1));
        client.setReviewPublishedClient(true);
        client.setGenderClient(GenderClient.M);

        List<Client> clients = Arrays.asList(client);

        Mockito.when(clientQueryUseCase.getAll()).thenReturn(clients);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idUser", is(1)))
                .andExpect(jsonPath("$[0].phoneNumberClient", is(123456789)));
    }

    @Test
    public void testCreateClient() throws Exception {
        // Build request DTO
        ClientRequest request = new ClientRequest();
        request.setIdUser(1);
        request.setBirthdayClient(LocalDate.of(2000, 1, 1));
        request.setPersonalAdressClient(new Adress("75001", "1 rue de Paris", "Paris", "France"));
        request.setProfessionalAdressClient(new Adress("69001", "2 rue de Lyon", "Lyon", "France"));
        request.setPhoneNumberClient(123456789);
        request.setReviewTitleClient("Super séjour");
        request.setReviewTextClient("Très bon service");
        request.setReviewNoteClient(5);
        request.setNbBookingClient(2);
        request.setGdprConsentDateClient(LocalDate.of(2024, 1, 1));
        request.setDataRetentionLimitClient(LocalDate.of(2025, 1, 1));
        request.setAnonymizedClient(false);
        request.setReviewCreatedAtClient(LocalDate.of(2024, 2, 1));
        request.setReviewIsPublishedClient(true);
        request.setGenderClient(GenderClient.M);

        // Domain object returned by service
        Client client = new Client();
        client.setIdClient(1);
        client.setIdUser(1);
        client.setBirthdayClient(LocalDate.of(2000, 1, 1));
        client.setPersonalAdressClient(new Adress("75001", "1 rue de Paris", "Paris", "France"));
        client.setProfessionalAdressClient(new Adress("69001", "2 rue de Lyon", "Lyon", "France"));
        client.setPhoneNumberClient(123456789);
        client.setReviewTitleClient("Super séjour");
        client.setReviewTextClient("Très bon service");
        client.setReviewNoteClient(5);
        client.setNbBookingClient(2);
        client.setGdprConsentDateClient(LocalDate.of(2024, 1, 1));
        client.setDataRetentionLimitClient(LocalDate.of(2025, 1, 1));
        client.setAnonymizedClient(false);
        client.setReviewCreatedAtClient(LocalDate.of(2024, 2, 1));
        client.setReviewPublishedClient(true);
        client.setGenderClient(GenderClient.M);

        Mockito.when(clientCommandUseCase.save(any(Client.class))).thenReturn(client);
        mockMvc.perform(MockMvcRequestBuilders.post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idClient", is(1)))
                .andExpect(jsonPath("$.idUser", is(1)))
                .andExpect(jsonPath("$.phoneNumberClient", is(123456789)));
    }
}
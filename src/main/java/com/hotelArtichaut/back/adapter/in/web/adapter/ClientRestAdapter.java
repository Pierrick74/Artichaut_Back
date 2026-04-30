package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.client.ClientRequest;
import com.hotelArtichaut.back.adapter.in.web.client.ClientResponse;
import com.hotelArtichaut.back.adapter.in.web.user.UserResponse;
import com.hotelArtichaut.back.domain.model.Client;
import com.hotelArtichaut.back.domain.port.in.client.ClientCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.client.ClientQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientRestAdapter {
    private final ClientCommandUseCase clientCommandUseCase;
    private final ClientQueryUseCase clientQueryUseCase;

    // @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN', 'CLIENT')")
    @PostMapping
    public ResponseEntity<ClientResponse> create(@RequestBody ClientRequest request) {

        List<ClientResponse> responses = clientQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();

        int max = 0;
        for(ClientResponse c: responses)
        {
            if(c.getIdClient()>max)
            {
                max = c.getIdClient();
            }
        }

        Client command = new Client(
                max,
                request.getIdUser(),
                request.getNameClient(),
                request.getSurnameClient(),
                request.getEmailClient(),
                request.getPasswordClient(),
                request.getBirthdayClient(),
                request.getPersonalAdressClient(),
                request.getProfessionalAdressClient(),
                request.getPhoneNumberClient(),
                request.getReviewTitleClient(),
                request.getReviewTextClient(),
                request.getReviewNoteClient(),
                request.getNbBookingClient(),
                request.getGdprConsentDateClient(),
                request.getDataRetentionLimitClient(),
                request.isAnonymizedClient(),
                request.getReviewCreatedAtClient(),
                request.isReviewIsPublishedClient(),
                request.getGenderClient()
        );
        Client saved = clientCommandUseCase.save(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }


    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> update(@PathVariable int id, @RequestBody ClientRequest request) {

        Client command = new Client(
                id,
                request.getIdUser(),
                request.getNameClient(),
                request.getSurnameClient(),
                request.getEmailClient(),
                request.getPasswordClient(),
                request.getBirthdayClient(),
                request.getPersonalAdressClient(),
                request.getProfessionalAdressClient(),
                request.getPhoneNumberClient(),
                request.getReviewTitleClient(),
                request.getReviewTextClient(),
                request.getReviewNoteClient(),
                request.getNbBookingClient(),
                request.getGdprConsentDateClient(),
                request.getDataRetentionLimitClient(),
                request.isAnonymizedClient(),
                request.getReviewCreatedAtClient(),
                request.isReviewIsPublishedClient(),
                request.getGenderClient()
        );
        clientCommandUseCase.update(id, command);
        return ResponseEntity.ok(toResponse(command));
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> delete(@PathVariable String email) {
        clientCommandUseCase.delete(email);
        return ResponseEntity.noContent().build();
    }

    /*
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getById(@PathVariable int id) {
        Client client = clientQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(client));
    }
*/

    @GetMapping("/{email}")
    public ResponseEntity<ClientResponse> getByEmail(@PathVariable String email) {
        Client client = clientQueryUseCase.getByEmail(email);
        return ResponseEntity.ok(toResponse(client));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAll() {
        List<ClientResponse> responses = clientQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getIdClient(),
                client.getIdUser(),
                client.getBirthdayClient(),
                client.getPersonalAdressClient(),
                client.getProfessionalAdressClient(),
                client.getPhoneNumberClient(),
                client.getReviewTitleClient(),
                client.getReviewTextClient(),
                client.getReviewNoteClient(),
                client.getNbBookingClient(),
                client.getGdprConsentDateClient(),
                client.getDataRetentionLimitClient(),
                client.isAnonymizedClient(),
                client.getReviewCreatedAtClient(),
                client.isReviewPublishedClient(),
                client.getGenderClient()
        );
    }

}
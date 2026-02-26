package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.adapter.in.web.client.ClientResponse;
import com.hotelArtichaut.back.domain.model.Client;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ClientQueryUseCase {

    Client getById(int id);
    List<ClientResponse> getAll();
}

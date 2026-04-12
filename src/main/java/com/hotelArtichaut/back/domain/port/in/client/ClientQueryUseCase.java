package com.hotelArtichaut.back.domain.port.in.client;

import com.hotelArtichaut.back.adapter.in.web.client.ClientResponse;
import com.hotelArtichaut.back.domain.model.Client;

import java.util.List;

public interface ClientQueryUseCase {

    Client getById(int id);
    List<Client> getAll();
    java.util.Optional<Client> findByUserId(int userId);
}

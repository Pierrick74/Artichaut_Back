package com.hotelArtichaut.back.domain.port.in.client;

import com.hotelArtichaut.back.domain.model.Client;

public interface ClientCommandUseCase {
    Client create(Client client);
    Client update(int id, Client client);
    void delete(String email);
    Client save(Client client);
    Client updateByEmail(String email, Client client);
}

package com.hotelArtichaut.back.domain.port.in.client;

import com.hotelArtichaut.back.domain.model.Client;

public interface ClientCommandUseCase {
    Client create(Client client);
    Client update(Client client);
    void delete(int id);
    Client save(Client client);

}

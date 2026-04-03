package com.hotelArtichaut.back.adapter.out.persistence.repository.client;

import com.hotelArtichaut.back.domain.model.Client;
import com.hotelArtichaut.back.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface ClientJpaRepository {

    Client create(Client client);
    Client update(int id, Client client);
    void delete(String email);
    Optional<Client> findById(int id);
    List<Client> findAll();
    Client save(Client client);
    Optional<Client> findByEmail(String email);

}

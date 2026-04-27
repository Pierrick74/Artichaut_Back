package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientJpaRepository;
import com.hotelArtichaut.back.domain.exception.ClientAlreadyExistsForUserException;
import com.hotelArtichaut.back.domain.exception.ClientNotFoundException;
import com.hotelArtichaut.back.domain.exception.UserNotFoundException;
import com.hotelArtichaut.back.domain.model.Client;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.port.in.client.ClientCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.client.ClientQueryUseCase;
import com.hotelArtichaut.back.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class ClientDomainService implements ClientCommandUseCase, ClientQueryUseCase {


    private final ClientJpaRepository clientJpaRepository;
    private final UserRepositoryPort userRepositoryPort;


    public ClientDomainService(ClientJpaRepository clientJpaRepository, UserRepositoryPort userRepositoryPort)
    {
        this.clientJpaRepository = clientJpaRepository;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    public Client create(Client client)
    {
        List<Client> existingClients = clientJpaRepository.findAll();
        List<User> existingUsers = userRepositoryPort.findAll();

        boolean invalidClient = existingClients.stream().anyMatch(c -> c.getIdClient() == client.getIdClient());

        if(invalidClient)
        {
            throw new IllegalArgumentException("Client déjà dans la base");
        }

        boolean inUser = existingUsers.stream().anyMatch(u -> u.getIdUser() == client.getIdUser());

        if(!inUser)
        {
            throw new IllegalArgumentException("Client n'est pas dans la base user");
        }

        Client saved = clientJpaRepository.save(client);
        return getById(saved.getIdClient());

    }

    @Override
    public Client update(int id, Client client)
    {
        clientJpaRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
        client.setIdClient(id);
        return clientJpaRepository.save(client);
    }

    @Override
    public void delete(int id)
    {
        clientJpaRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
        clientJpaRepository.delete(id);
    }

    @Override
    public Client getById(int id)
    {
        Client client = clientJpaRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
        return client;
    }

    @Override
    public List<Client> getAll()
    {
        return clientJpaRepository.findAll().stream().toList();
    }

    @Override
    public Client save(Client client) {
        boolean userExists = userRepositoryPort.findAll().stream()
                .anyMatch(u -> u.getIdUser() == client.getIdUser());

        if (!userExists) {
            throw new UserNotFoundException("User not found: " + client.getIdUser());
        }

        boolean clientAlreadyExistsForUser = clientJpaRepository.findAll().stream()
                .anyMatch(c -> c.getIdUser() == client.getIdUser());

        if (clientAlreadyExistsForUser) {
            throw new ClientAlreadyExistsForUserException(client.getIdUser());
        }

        return clientJpaRepository.save(client);
    }

    @Override
    public Optional<Client> findByUserId(int userId) {
        return clientJpaRepository.findByUserId(userId);
    }

}

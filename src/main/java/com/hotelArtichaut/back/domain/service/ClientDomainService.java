package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientJpaRepository;
import com.hotelArtichaut.back.domain.port.in.client.ClientCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.client.ClientQueryUseCase;

public class ClientDomainService implements ClientCommandUseCase, ClientQueryUseCase {


    private final ClientJpaRepository clientJpaRepository;

    private ClientDomainService(ClientJpaRepository clientJpaRepository)
    {
        this.clientJpaRepository = clientJpaRepository;
    }
}

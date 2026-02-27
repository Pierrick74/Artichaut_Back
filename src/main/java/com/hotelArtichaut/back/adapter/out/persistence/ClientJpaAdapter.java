package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.UserJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientSpringDataRepository;
import com.hotelArtichaut.back.domain.model.Client;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ClientJpaAdapter implements ClientJpaRepository {

    private final ClientSpringDataRepository clientSpringDataRepository;

    @Override
    public Client save(Client client)
    {
        ClientJpaEntity entity = toEntity(client);
        ClientJpaEntity saved = clientSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Client> findById(int id)
    {
        return clientSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Client> findAll()
    {
        return clientSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void delete(int id)
    {
        clientSpringDataRepository.deleteById(id);
    }

    private ClientJpaEntity toEntity(Client client)
    {
        return new ClientJpaEntity(
                client.getIdClient(),
                client.getBirthdayClient(),
                client.getIdPersonalAdressClient(),
                client.getIdProfessionalAdressClient(),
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

    private Client toDomain(ClientJpaEntity entity)
    {
        return new Client(
                entity.getIdClient(),
                entity.getBirthdayClient(),
                entity.getIdPersonalAdressClient(),
                entity.getIdProfessionalAdressClient(),
                entity.getPhoneNumberClient(),
                entity.getReviewTitleClient(),
                entity.getReviewTextClient(),
                entity.getReviewNoteClient(),
                entity.getNbBookingClient(),
                entity.getGdprConsentDateClient(),
                entity.getDataRetentionLimitClient(),
                entity.isAnonymizedClient(),
                entity.getReviewCreatedAtClient(),
                entity.isReviewPublishedClient(),
                entity.getGenderClient()
        );
    }

    @Override
    public Client create(Client client)
    {
        ClientJpaEntity entity = new ClientJpaEntity();
        entity.setIdClient(client.getIdClient());
                entity.setBirthdayClient(client.getBirthdayClient());
                entity.setIdPersonalAdressClient(client.getIdPersonalAdressClient());
                entity.setIdProfessionalAdressClient(client.getIdProfessionalAdressClient());
                entity.setPhoneNumberClient(client.getPhoneNumberClient());
                entity.setReviewTitleClient(client.getReviewTitleClient());
                entity.setReviewTextClient(client.getReviewTextClient());
                entity.setReviewNoteClient(client.getReviewNoteClient());
                entity.setNbBookingClient(client.getNbBookingClient());
                entity.setGdprConsentDateClient(client.getGdprConsentDateClient());
                entity.setDataRetentionLimitClient( client.getDataRetentionLimitClient());
                entity.setAnonymizedClient(client.isAnonymizedClient());
                entity.setReviewCreatedAtClient(client.getReviewCreatedAtClient());
                entity.setReviewPublishedClient(client.isReviewPublishedClient());
                entity.setGenderClient(client.getGenderClient());
        ClientJpaEntity saved = clientSpringDataRepository.save(entity);
        return toDomain(saved);
    }


    @Override
    public Client update(int id, Client client)
    {
        ClientJpaEntity entity = clientSpringDataRepository.findById(id)
                .orElseThrow();
        entity.setBirthdayClient(client.getBirthdayClient());
        entity.setIdPersonalAdressClient(client.getIdPersonalAdressClient());
        entity.setIdProfessionalAdressClient(client.getIdProfessionalAdressClient());
        entity.setPhoneNumberClient(client.getPhoneNumberClient());
        entity.setReviewTitleClient(client.getReviewTitleClient());
        entity.setReviewTextClient(client.getReviewTextClient());
        entity.setReviewNoteClient(client.getReviewNoteClient());
        entity.setNbBookingClient(client.getNbBookingClient());
        entity.setGdprConsentDateClient(client.getGdprConsentDateClient());
        entity.setDataRetentionLimitClient( client.getDataRetentionLimitClient());
        entity.setAnonymizedClient(client.isAnonymizedClient());
        entity.setReviewCreatedAtClient(client.getReviewCreatedAtClient());
        entity.setReviewPublishedClient(client.isReviewPublishedClient());
        entity.setGenderClient(client.getGenderClient());

        ClientJpaEntity saved = clientSpringDataRepository.save(entity);
        return toDomain(saved);




}

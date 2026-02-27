package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.in.web.adress.Adress;
import com.hotelArtichaut.back.adapter.out.persistence.entity.AdressJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.adress.AdressSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientSpringDataRepository;
import com.hotelArtichaut.back.domain.model.Client;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ClientJpaAdapter implements ClientJpaRepository {

    private final ClientSpringDataRepository clientSpringDataRepository;
    private final AdressSpringDataRepository adressSpringDataRepository;

    @Override
    public Client save(Client client)
    {
        ClientJpaEntity entity = toEntity(client);
        adressSpringDataRepository.save(toAdressEntity(client.getProfessionalAdressClient()));
        adressSpringDataRepository.save(toAdressEntity(client.getPersonalAdressClient()));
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

    private AdressJpaEntity toAdressEntity(Adress adress)
    {
        return new AdressJpaEntity(
                adress.getIdAdress(),
                adress.getZipCode(),
                adress.getStreetName(),
                adress.getCityName(),
                adress.getCountryName()
        );
    }

    private ClientJpaEntity toEntity(Client client)
    {
        return new ClientJpaEntity(
                client.getIdClient(),
                client.getIdUser(),
                client.getBirthdayClient(),
                client.getPersonalAdressClient().getIdAdress(),
                client.getProfessionalAdressClient().getIdAdress(),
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

    private Adress adressJpaEntityToAdress(AdressJpaEntity entity)
    {
        return new Adress(
                entity.getIdAdress(),
                entity.getZipCode(),
                entity.getStreetName(),
                entity.getCityName(),
                entity.getCountryName()
        );
    }

    private AdressJpaEntity adressToAdressJpaEntity(Adress adress)
    {
        return new AdressJpaEntity(
                adress.getIdAdress(),
                adress.getZipCode(),
                adress.getStreetName(),
                adress.getCityName(),
                adress.getCountryName()
        );
    }

    private Client toDomain(ClientJpaEntity entity)
    {
        return new Client(
                entity.getIdClient(),
                entity.getIdUser(),
                entity.getBirthdayClient(),
                adressJpaEntityToAdress(adressSpringDataRepository.getById(entity.getIdPersonalAdressClient())),
                adressJpaEntityToAdress(adressSpringDataRepository.getById(entity.getIdProfessionalAdressClient())),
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

        adressSpringDataRepository.save(adressToAdressJpaEntity(client.getProfessionalAdressClient()));
        adressSpringDataRepository.save(adressToAdressJpaEntity(client.getPersonalAdressClient()));

        ClientJpaEntity entity = new ClientJpaEntity();
        entity.setIdClient(client.getIdClient());
                entity.setBirthdayClient(client.getBirthdayClient());
                entity.setIdPersonalAdressClient(client.getPersonalAdressClient().getIdAdress());
                entity.setIdProfessionalAdressClient(client.getProfessionalAdressClient().getIdAdress());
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
    public Client update(int id, Client client) {
        ClientJpaEntity entity = clientSpringDataRepository.findById(id)
                .orElseThrow();
        entity.setBirthdayClient(client.getBirthdayClient());
        entity.setIdPersonalAdressClient(client.getPersonalAdressClient().getIdAdress());
        entity.setIdProfessionalAdressClient(client.getProfessionalAdressClient().getIdAdress());
        entity.setPhoneNumberClient(client.getPhoneNumberClient());
        entity.setReviewTitleClient(client.getReviewTitleClient());
        entity.setReviewTextClient(client.getReviewTextClient());
        entity.setReviewNoteClient(client.getReviewNoteClient());
        entity.setNbBookingClient(client.getNbBookingClient());
        entity.setGdprConsentDateClient(client.getGdprConsentDateClient());
        entity.setDataRetentionLimitClient(client.getDataRetentionLimitClient());
        entity.setAnonymizedClient(client.isAnonymizedClient());
        entity.setReviewCreatedAtClient(client.getReviewCreatedAtClient());
        entity.setReviewPublishedClient(client.isReviewPublishedClient());
        entity.setGenderClient(client.getGenderClient());

        ClientJpaEntity saved = clientSpringDataRepository.save(entity);
        adressSpringDataRepository.save(adressToAdressJpaEntity(client.getProfessionalAdressClient()));
        adressSpringDataRepository.save(adressToAdressJpaEntity(client.getPersonalAdressClient()));
        return toDomain(saved);
    }



}

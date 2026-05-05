package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.in.web.adress.Adress;
import com.hotelArtichaut.back.adapter.out.persistence.entity.AdressJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.adress.AdressSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserSpringDataRepository;
import com.hotelArtichaut.back.domain.model.Client;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ClientJpaAdapter implements ClientJpaRepository {

    private final ClientSpringDataRepository clientSpringDataRepository;
    private final AdressSpringDataRepository adressSpringDataRepository;
    @Autowired
    private UserSpringDataRepository userRepository;

    @Override
    public Client save(Client client)
    {
        applyGdprDefaults(client);
        ClientJpaEntity entity = toEntity(client);

        if (client.getProfessionalAdressClient() != null) {
            adressSpringDataRepository.save(toAdressEntity(client.getProfessionalAdressClient()));
        }

        if (client.getPersonalAdressClient() != null) {
            adressSpringDataRepository.save(toAdressEntity(client.getPersonalAdressClient()));
        }


        ClientJpaEntity saved = clientSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    private void applyGdprDefaults(Client client) {
        if (client.getIdClient() > 0) {
            clientSpringDataRepository.findById(client.getIdClient()).ifPresent(existing -> {
                if (client.getGdprConsentDateClient() == null) {
                    client.setGdprConsentDateClient(existing.getGdprConsentDateClient());
                }
                if (client.getDataRetentionLimitClient() == null) {
                    client.setDataRetentionLimitClient(existing.getDataRetentionLimitClient());
                }
            });
        }
        if (client.getGdprConsentDateClient() == null) {
            client.setGdprConsentDateClient(LocalDate.now());
        }
        if (client.getDataRetentionLimitClient() == null) {
            client.setDataRetentionLimitClient(LocalDate.now().plusYears(3));
        }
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
    public void delete(int id) {
        ClientJpaEntity entity = clientSpringDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found: " + id));

        if (entity.getUser() != null) {
            entity.getUser().setClient(null);
            entity.setUser(null);
        }

        entity.setPersonalAdressClient(null);
        entity.setProfessionalAdressClient(null);

        clientSpringDataRepository.delete(entity);
    }

    private AdressJpaEntity toAdressEntity(Adress adress)
    {
        if (adress == null) {
            return null;
        }


        AdressJpaEntity entity = new AdressJpaEntity();

        entity.setZipCode(adress.getZipCode());
        entity.setStreetName(adress.getStreetName());
        entity.setCityName(adress.getCityName());
        entity.setCountryName(adress.getCountryName());

        return entity;
    }

    private ClientJpaEntity toEntity(Client client)
    {
        ClientJpaEntity entity = new ClientJpaEntity();

        entity.setIdClient(client.getIdClient());

        var user = userRepository.findById(client.getIdUser())
                .orElseThrow(() -> new RuntimeException("User not found for id " + client.getIdUser()));
        entity.setUser(user);

        entity.setBirthdayClient(client.getBirthdayClient());
        entity.setPersonalAdressClient(adressToAdressJpaEntity(client.getPersonalAdressClient()));
        entity.setProfessionalAdressClient(adressToAdressJpaEntity(client.getProfessionalAdressClient()));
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

        return entity;
    }

    private Adress adressJpaEntityToAdress(AdressJpaEntity entity)
    {

        if (entity == null) {
            return null;
        }
        return new Adress(
                entity.getZipCode(),
                entity.getStreetName(),
                entity.getCityName(),
                entity.getCountryName()
        );
    }

    private AdressJpaEntity adressToAdressJpaEntity(Adress adress)
    {
        if (adress == null) {
            return null;
        }

        AdressJpaEntity entity = new AdressJpaEntity();

        entity.setZipCode(adress.getZipCode());
        entity.setStreetName(adress.getStreetName());
        entity.setCityName(adress.getCityName());
        entity.setCountryName(adress.getCountryName());

        return entity;
    }

    private Client toDomain(ClientJpaEntity entity)
    {
        return new Client(
                entity.getIdClient(),
                entity.getUser().getIdUser(),
                entity.getBirthdayClient(),
                adressJpaEntityToAdress(entity.getPersonalAdressClient()),
                adressJpaEntityToAdress(entity.getProfessionalAdressClient()),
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
    public Optional<Client> findByUserId(int userId) {
        return clientSpringDataRepository.findByUser_IdUser(userId).map(this::toDomain);
    }

    @Override
    public Client create(Client client)
    {
        if (client.getProfessionalAdressClient() != null) {
            adressSpringDataRepository.save(adressToAdressJpaEntity(client.getProfessionalAdressClient()));
        }


        adressSpringDataRepository.save(adressToAdressJpaEntity(client.getPersonalAdressClient()));

        if(!userRepository.existsById(client.getIdUser())) {
            throw new RuntimeException("User not found for id " + client.getIdUser());
        }

        ClientJpaEntity entity = new ClientJpaEntity();
        entity.setIdClient(client.getIdClient());
        var user = userRepository.findById(client.getIdUser())
                .orElseThrow(() -> new RuntimeException("User not found for id " + client.getIdUser()));
        entity.setUser(user);
                entity.setBirthdayClient(client.getBirthdayClient());

        entity.setPersonalAdressClient(adressToAdressJpaEntity(client.getPersonalAdressClient()));
        entity.setProfessionalAdressClient(adressToAdressJpaEntity(client.getProfessionalAdressClient()));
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

        if (entity.getUser() == null || entity.getUser().getIdUser() != client.getIdUser()) {
            throw new RuntimeException("Client does not belong to this user");
        }

        entity.setPersonalAdressClient(adressToAdressJpaEntity(client.getPersonalAdressClient()));
        entity.setProfessionalAdressClient(adressToAdressJpaEntity(client.getProfessionalAdressClient()));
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

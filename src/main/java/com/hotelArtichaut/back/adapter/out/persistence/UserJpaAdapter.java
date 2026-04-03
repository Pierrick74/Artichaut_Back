package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.UserJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserSpringDataRepository;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class UserJpaAdapter implements UserRepositoryPort {

    private final UserSpringDataRepository userSpringDataRepository;

    @Override
    public User save(User user) {
        UserJpaEntity entity = toEntity(user);
        UserJpaEntity saved = userSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(int id) {
        return userSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userSpringDataRepository.findByEmailUser(email).map(this::toDomain);
    }



    @Override
    public List<User> findAll() {
        return userSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deletedById(int id) {
        userSpringDataRepository.deleteById(id);
    }

    private UserJpaEntity toEntity(User user)
    {
        return UserJpaEntity.builder()
                .idUser(user.getIdUser())
                .nameUser(user.getNameUser())
                .surnameUser(user.getSurnameUser())
                .emailUser(user.getEmailUser())
                .passwordUser(user.getPasswordUser())
                .UserRole(user.getUserRole())
                .build();
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getIdUser(),
                entity.getNameUser(),
                entity.getSurnameUser(),
                entity.getEmailUser(),
                entity.getPasswordUser(),
                entity.getUserRole()
        );
    }


}

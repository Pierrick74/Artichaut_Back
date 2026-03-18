package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.UserJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserSpringDataRepository;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class UserJpaAdapter implements UserJpaRepository {

    private final UserSpringDataRepository userSpringDataRepository;

    @Override
    public User save(User user)
    {
        UserJpaEntity entity = toEntity(user);
        UserJpaEntity saved = userSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(int id)
    {
        return userSpringDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<User> findAll()
    {
        return userSpringDataRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deletedById(int id)
    {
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

    private User toDomain(UserJpaEntity entity)
    {
        return new User(
                entity.getIdUser(),
                entity.getNameUser(),
                entity.getSurnameUser(),
                entity.getEmailUser(),
                entity.getPasswordUser(),
                entity.getUserRole()
        );
    }

    @Override
    public User create(User user)
    {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setIdUser(user.getIdUser());
        entity.setNameUser(user.getNameUser());
        entity.setSurnameUser(user.getSurnameUser());
        entity.setEmailUser(user.getEmailUser());
        entity.setPasswordUser(user.getPasswordUser());
        entity.setUserRole(UserRole.CLIENT);
        UserJpaEntity saved = userSpringDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public User update(int id, User user)
    {
        UserJpaEntity entity = userSpringDataRepository.findById(id)
                .orElseThrow();
        entity.setNameUser(user.getNameUser());
        entity.setSurnameUser(user.getSurnameUser());
        entity.setEmailUser(user.getEmailUser());
        entity.setPasswordUser(user.getPasswordUser());
        UserJpaEntity saved = userSpringDataRepository.save(entity);
        return toDomain(saved);
    }


}

package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.domain.exception.UserNotFoundException;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import com.hotelArtichaut.back.domain.port.in.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.UserQueryUseCase;
import com.hotelArtichaut.back.domain.port.out.UserRepositoryPort;

import java.util.List;

public class UserDomainService implements UserCommandUseCase, UserQueryUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public UserDomainService(UserJpaRepository userJpaRepository)
    {
        this.userJpaRepository = userJpaRepository;
    }


    @Override
    public User create(User user)
    {
        if (!user.getEmailUser().contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
        if (userRepositoryPort.findByEmail(user.getEmailUser()).isPresent()) {
            throw new IllegalArgumentException("Utilisateur déjà présent");
        }
        return userRepositoryPort.save(user);
    }

    @Override
    public User update(int id, User user)
    {
        userJpaRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        user.setIdUser(id);
        return userRepositoryPort.save(user);
    }

    @Override
    public void delete(int id)
    {
        userJpaRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        userJpaRepository.deletedById(id);
    }

    @Override
    public User updateUserRole(int id, UserRole userRole)
    {
        User user = userJpaRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        user.setUserRole(userRole);
        return userRepositoryPort.save(user);
    }

    @Override
    public User getById(int id)
    {
        User user = userJpaRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        return user;
    }

    @Override
    public List<User> getAll()
    {
        return userRepositoryPort.findAll().stream().toList();
    }

    @Override
    public User save(User user)
    {
        return userRepositoryPort.save(user);
    }
}

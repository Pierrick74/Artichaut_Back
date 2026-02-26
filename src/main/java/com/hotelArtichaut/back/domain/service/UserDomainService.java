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

    public UserDomainService(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }


    @Override
    public User create(User user)
    {
        List<User> existingUsers = userRepositoryPort.findAll();
        boolean invalidUser = existingUsers.stream().anyMatch(u -> u.getIdUser() == user.getIdUser() || u.getEmailUser().equals(user.getEmailUser()));
        if(invalidUser)
        {
            throw new IllegalArgumentException("Utilisateur invalide");
        }
        boolean validEmail = user.getEmailUser().contains("@");
        if(!validEmail)
        {
            throw new IllegalArgumentException("Email invalide");
        }
        User saved = userRepositoryPort.save(user);
        return getById(saved.getIdUser());
    }

    @Override
    public User update(int id, User user)
    {
        userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        user.setIdUser(id);
        return userRepositoryPort.save(user);
    }

    @Override
    public void delete(int id)
    {
        userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userRepositoryPort.deletedById(id);
    }

    @Override
    public User updateUserRole(int id, UserRole userRole)
    {
        User user = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        user.setUserRole(userRole);
        return userRepositoryPort.save(user);
    }

    @Override
    public User getById(int id)
    {
        User user = userRepositoryPort.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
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

        List<User> existingUsers = userRepositoryPort.findAll();
        boolean invalidUser = existingUsers.stream().anyMatch(u -> u.getIdUser() == user.getIdUser() || u.getEmailUser().equals(user.getEmailUser()));
        if(invalidUser)
        {
            throw new IllegalArgumentException("Utilisateur déjà présent");
        }
        boolean validEmail = user.getEmailUser().contains("@");
        if(!validEmail)
        {
            throw new IllegalArgumentException("Email invalide");
        }
        return userRepositoryPort.save(user);
    }
}

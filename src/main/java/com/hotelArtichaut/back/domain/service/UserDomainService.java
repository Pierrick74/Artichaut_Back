package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserJpaRepository;
import com.hotelArtichaut.back.domain.exception.UserNotFoundException;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import com.hotelArtichaut.back.domain.port.in.user.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.user.UserQueryUseCase;

import java.util.List;

public class UserDomainService implements UserCommandUseCase, UserQueryUseCase {

    private  final UserJpaRepository userJpaRepository;

    public UserDomainService(UserJpaRepository userJpaRepository)
    {
        this.userJpaRepository = userJpaRepository;
    }


    @Override
    public User create(User user)
    {
        List<User> existingUsers = userJpaRepository.findAll();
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
        User saved = userJpaRepository.save(user);
        return getById(saved.getIdUser());
    }

    @Override
    public User update(int id, User user)
    {
        userJpaRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        user.setIdUser(id);
        return userJpaRepository.save(user);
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
        return userJpaRepository.save(user);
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
        return userJpaRepository.findAll().stream().toList();
    }

    @Override
    public User save(User user)
    {

        List<User> existingUsers = userJpaRepository.findAll();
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
        user.setPasswordUser(Integer.toString(user.getPasswordUser().hashCode()));
        return userJpaRepository.save(user);
    }




}

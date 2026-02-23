package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.UserJpaRepository;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.port.in.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.UserQueryUseCase;

import java.util.List;

public class UserDomainService implements UserCommandUseCase, UserQueryUseCase {

    private  UserJpaRepository userJpaRepository;

    public UserDomainService(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }


    public UserDomainService(){

    }

    @Override
    public User create(User user)
    {
        return userJpaRepository.create(user);
    }

    @Override
    public User update(int id, User user)
    {
        return userJpaRepository.update(id, user);
    }

    @Override
    public void delete(int id)
    {
        userJpaRepository.delete(id);
    }

    @Override
    public User getById(int id)
    {
        return userJpaRepository.getById(id);
    }

    @Override
    public List<User> getAll()
    {
        return userJpaRepository.getAll();
    }




}

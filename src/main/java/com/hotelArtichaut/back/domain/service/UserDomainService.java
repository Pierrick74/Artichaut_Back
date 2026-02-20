package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.port.in.PromocodeQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.UserQueryUseCase;

import java.util.List;

public class UserDomainService implements UserCommandUseCase, UserQueryUseCase {
/*
    private final UserJpaRepository userJpaRepository;

    public UserDomainService(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    */
    public UserDomainService(){

    }

    @Override
    public User create(User user)
    {
        return UserJpaRepository.create(user);
    }

    @Override
    public User update(int id, User user)
    {
        return UserJpaRepository.update(user);
    }

    @Override
    public void delete(int id)
    {
        UserJpaRespository.delete(id);
    }

    @Override
    public User getById(int id)
    {
        return UserJpaRepository.getById(id);
    }

    @Override
    public List<User> getAll()
    {
        return UserJparepository.getAll();
    }




}

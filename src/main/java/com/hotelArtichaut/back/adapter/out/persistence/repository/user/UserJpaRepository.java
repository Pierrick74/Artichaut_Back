package com.hotelArtichaut.back.adapter.out.persistence.repository.user;

import com.hotelArtichaut.back.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface UserJpaRepository {

    User save(User user);
    Optional<User> findById(int id);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    void deletedById(int id);
}


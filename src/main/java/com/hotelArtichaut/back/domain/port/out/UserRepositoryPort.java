package com.hotelArtichaut.back.domain.port.out;

import com.hotelArtichaut.back.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {
    User save(User user);
    Optional<User> findById(int id);
    List<User> findAll();
    void deletedById(int id);
    Optional <User> findByEmail(String email);
}

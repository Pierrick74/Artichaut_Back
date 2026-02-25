package com.hotelArtichaut.back.adapter.out.persistence.repository.user;

import com.hotelArtichaut.back.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserJpaRepository {
    User create(User user);
    User update(int id, User user);
    void deletedById(int id);
    Optional<User> findById(int id);
    List<User> findAll();
    User save(User user);


}

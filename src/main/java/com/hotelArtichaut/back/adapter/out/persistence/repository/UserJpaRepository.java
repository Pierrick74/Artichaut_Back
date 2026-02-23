package com.hotelArtichaut.back.adapter.out.persistence.repository;

import com.hotelArtichaut.back.domain.model.User;
import java.util.List;

public interface UserJpaRepository {
    User create(User user);
    User update(int id, User user);
    void cancel(int id);
    void delete(int id);
    User getById(int id);
    List<User>  getAll();


}

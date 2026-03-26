package com.hotelArtichaut.back.domain.port.in.user;

import com.hotelArtichaut.back.domain.model.User;

import java.util.List;

public interface UserQueryUseCase {

    User getById(int id);
    List<User>getAll();
}

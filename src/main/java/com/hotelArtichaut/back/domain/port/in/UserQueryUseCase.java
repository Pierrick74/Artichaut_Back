package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.adapter.in.web.UserResponse;
import com.hotelArtichaut.back.domain.model.User;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UserQueryUseCase {

    User getById(int id);
    List<User>getAll();
}

package com.hotelArtichaut.back.domain.port.in;

import com.hotelArtichaut.back.domain.model.User;

public interface UserCommandUseCase {
    User create(User user);
    User update(int id, User user);
    void delete(int id);

}

package com.hotelArtichaut.back.domain.port.in.user;

import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;

public interface UserCommandUseCase {
    User create(User user);
    User update(int id, User user);
    void delete(int id);
    User updateUserRole(int id, UserRole userRole);
    User save(User user);

}

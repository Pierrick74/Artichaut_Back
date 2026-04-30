package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.user.UserRequest;
import com.hotelArtichaut.back.adapter.in.web.user.UserResponse;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import com.hotelArtichaut.back.domain.port.in.user.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.user.UserQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//TODO: changer le user role par défaut
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestAdapter {

    private final UserCommandUseCase userCommandUseCase;
    private final UserQueryUseCase userQueryUseCase;

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        List<UserResponse> responses = userQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<UserResponse> create(@RequestBody UserRequest request) {

        List<UserResponse> responses = userQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();

        int max = 0;
        for(UserResponse u: responses)
        {
            if(u.getIdUser()>max)
            {
                max = u.getIdUser();
            }
        }

        User command = new User(
                max,
                request.getNameUser(),
                request.getSurnameUser(),
                request.getEmailUser(),
                request.getPasswordUser(),
                request.getUserRole()
        );
        User saved = userCommandUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable int id, @RequestBody UserRequest request) {
        User command = new User(
                id,
                request.getNameUser(),
                request.getSurnameUser(),
                request.getEmailUser(),
                request.getPasswordUser(),
                request.getUserRole()
        );
        userCommandUseCase.update(id, command);
        return ResponseEntity.ok(toResponse(command));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/role/{id}")
    public ResponseEntity<UserResponse> updateRole(@PathVariable int id, @RequestBody UserRole userRole)
    {
        User updatedUser = userCommandUseCase.updateUserRole(id, userRole);
        return ResponseEntity.ok(toResponse(updatedUser));
    }


    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        userCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable int id) {
        User user = userQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getIdUser(),
                user.getNameUser(),
                user.getSurnameUser(),
                user.getEmailUser(),
                user.getUserRole()
        );
    }
}
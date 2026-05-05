package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.user.UserMeUpdateRequest;
import com.hotelArtichaut.back.adapter.in.web.user.UserResponse;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.port.in.user.UserCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.user.UserQueryUseCase;
import com.hotelArtichaut.back.infrastructure.security.UserDetailsAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserMeRestAdapter {

    private final UserQueryUseCase userQueryUseCase;
    private final UserCommandUseCase userCommandUseCase;
    private final BCryptPasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal UserDetailsAdapter principal) {
        User user = userQueryUseCase.getById(principal.getUser().getIdUser());
        return ResponseEntity.ok(toResponse(user));
    }

    @PutMapping
    public ResponseEntity<UserResponse> updateMe(
            @AuthenticationPrincipal UserDetailsAdapter principal,
            @RequestBody UserMeUpdateRequest request
    ) {
        User existing = userQueryUseCase.getById(principal.getUser().getIdUser());
        String password = (request.getPasswordUser() == null || request.getPasswordUser().isBlank())
                ? existing.getPasswordUser()
                : passwordEncoder.encode(request.getPasswordUser());
        User updated = new User(
                existing.getIdUser(),
                request.getNameUser(),
                request.getSurnameUser(),
                request.getEmailUser(),
                password,
                existing.getUserRole()
        );
        User saved = userCommandUseCase.update(existing.getIdUser(), updated);
        return ResponseEntity.ok(toResponse(saved));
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

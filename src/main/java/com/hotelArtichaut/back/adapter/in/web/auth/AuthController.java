package com.hotelArtichaut.back.adapter.in.web.auth;

import com.hotelArtichaut.back.domain.model.Client;
import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import com.hotelArtichaut.back.domain.port.in.client.ClientQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.user.UserCommandUseCase;
import com.hotelArtichaut.back.infrastructure.security.JwtService;
import com.hotelArtichaut.back.infrastructure.security.UserDetailsAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserCommandUseCase userCommandUseCase;
    private final ClientQueryUseCase clientQueryUseCase;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder;
//TODO enlever la logique d'ici
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        User user = new User(
                0,
                request.getNameUser(),
                request.getSurnameUser(),
                request.getEmailUser(),
                passwordEncoder.encode(request.getPasswordUser()),
                UserRole.CLIENT
        );
        User savedUser = userCommandUseCase.create(user);

        UserDetails userDetails = new UserDetailsAdapter(savedUser);
        String token = jwtService.generateToken(userDetails);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(buildResponse(token, savedUser));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetailsAdapter userDetails = (UserDetailsAdapter) auth.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        User user = userDetails.getUser();

        return ResponseEntity.ok(buildResponse(token, user));
    }

    private AuthResponse buildResponse(String token, User user) {
        Integer idClient = clientQueryUseCase.findByUserId(user.getIdUser())
                .map(Client::getIdClient)
                .orElse(null);
        return new AuthResponse(
                token,
                jwtService.getExpirationTime(),
                user.getIdUser(),
                idClient,
                user.getNameUser(),
                user.getSurnameUser(),
                user.getUserRole().name()
        );
    }
}

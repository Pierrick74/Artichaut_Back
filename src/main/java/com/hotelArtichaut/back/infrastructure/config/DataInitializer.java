package com.hotelArtichaut.back.infrastructure.config;

import com.hotelArtichaut.back.domain.model.User;
import com.hotelArtichaut.back.domain.model.UserRole;
import com.hotelArtichaut.back.domain.port.out.UserRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DataInitializer implements ApplicationRunner {

    private final UserRepositoryPort userRepositoryPort;
    private final BCryptPasswordEncoder passwordEncoder;

    //recupere du .env
    @Value("${admin.email}")
    private String adminEmail;

    //recupere du .env
    @Value("${admin.password}")
    private String adminPassword;

    public DataInitializer(UserRepositoryPort userRepositoryPort, BCryptPasswordEncoder passwordEncoder) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepositoryPort.findByEmail(adminEmail).isEmpty()) {
            User admin = new User(
                    0,
                    "Admin",
                    "Artichaut",
                    adminEmail,
                    passwordEncoder.encode(adminPassword),
                    UserRole.SUPER_ADMIN
            );
            userRepositoryPort.save(admin);
            System.out.println("Compte admin par defaut cree : " + adminEmail);
        }
    }
}

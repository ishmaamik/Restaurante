package com.restaurant_backend.security;

import com.restaurant_backend.users.entity.Role;
import com.restaurant_backend.users.entity.User;
import com.restaurant_backend.users.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class InitialUserInitializer {

    @Bean
    public CommandLineRunner createInitialManager(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.initial-manager.email:}") String email,
            @Value("${app.initial-manager.password:}") String password
    ) {

        return args -> {

            if (email.isBlank() || password.isBlank()) {
                return;
            }

            if (userRepository.existsByEmail(email.trim().toLowerCase())) {
                return;
            }

            User manager = new User(
                    "Restaurant Manager",
                    email.trim().toLowerCase(),
                    passwordEncoder.encode(password),
                    Role.MANAGER
            );

            userRepository.save(manager);
        };
    }
}
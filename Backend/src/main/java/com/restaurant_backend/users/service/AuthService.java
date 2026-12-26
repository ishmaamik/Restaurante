package com.restaurant_backend.users.service;

import com.restaurant_backend.security.JwtService;

import com.restaurant_backend.users.dto.AuthResponse;
import com.restaurant_backend.users.dto.LoginRequest;
import com.restaurant_backend.users.dto.UserRequest;
import com.restaurant_backend.users.dto.UserResponse;

import com.restaurant_backend.users.entity.User;
import com.restaurant_backend.users.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserService userService,
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Register
    public AuthResponse register(UserRequest request) {

        UserResponse userResponse = userService.createUser(request);

        User user = userRepository.findById(userResponse.getId())
                .orElseThrow();

        String token = jwtService.generateToken(user);

        return new AuthResponse(token, userResponse);
    }

    // Login
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        String token = jwtService.generateToken(user);

        UserResponse userResponse = new UserResponse(
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getId()
        );

        return new AuthResponse(token, userResponse);
    }
}
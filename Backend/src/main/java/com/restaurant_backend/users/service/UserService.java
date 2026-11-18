package com.restaurant_backend.users.service;

import com.restaurant_backend.users.dto.UserRequest;
import com.restaurant_backend.users.dto.UserResponse;
import com.restaurant_backend.users.entity.Role;
import com.restaurant_backend.users.entity.User;
import com.restaurant_backend.users.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

public class UserService {
    private PasswordEncoder passwordEncoder;
    private UserRepository userRepository;

    public UserService(PasswordEncoder passwordEncoder, UserRepository userRepository){
        this.passwordEncoder= passwordEncoder;
        this.userRepository= userRepository;
    }

    public UserResponse createUser(UserRequest userRequest){

        if(userRepository.existsByEmail(userRequest.getEmail())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with this email already exists"
            );
        }

        String hashedPassword= passwordEncoder.encode(userRequest.getPassword());

        User user= new User(
                userRequest.getEmail(),
                userRequest.getName(),
                hashedPassword,
                Role.CUSTOMER
        );

        User savedUser= userRepository.save(user);

        return new UserResponse(
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }


}

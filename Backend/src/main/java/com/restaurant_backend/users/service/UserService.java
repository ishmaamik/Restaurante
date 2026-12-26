package com.restaurant_backend.users.service;

import com.restaurant_backend.users.dto.StaffRequest;
import com.restaurant_backend.users.dto.UserRequest;
import com.restaurant_backend.users.dto.UserResponse;
import com.restaurant_backend.users.entity.Role;
import com.restaurant_backend.users.entity.User;
import com.restaurant_backend.users.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private PasswordEncoder passwordEncoder;
    private UserRepository userRepository;

    public UserService(PasswordEncoder passwordEncoder, UserRepository userRepository){
        this.passwordEncoder= passwordEncoder;
        this.userRepository= userRepository;
    }

    public UserResponse createUser(UserRequest userRequest){

        String email= userRequest.getEmail().trim().toLowerCase();

        if(userRepository.existsByEmail(email)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with this email already exists"
            );
        }

        String hashedPassword= passwordEncoder.encode(userRequest.getPassword());

        User user= new User(
                userRequest.getName(),
                email,
                hashedPassword,
                Role.CUSTOMER
        );

        User savedUser= userRepository.save(user);

        return new UserResponse(
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getId()
        );
    }

    public UserResponse getUserByEmail(String mail){

        User user= userRepository.findByEmail(mail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User with that email does not exist")
                );

        return new UserResponse(
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getId()
        );
    }

    public UserResponse getUserById(Integer id){

        User user= userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User with that id does not exist")
                );

        return new UserResponse(
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getId()
        );
    }

    public List<UserResponse> getAllUsers(){
        List<User> users= userRepository.findAll();

        List<UserResponse> responses= new ArrayList<>();

        for(User user: users){
            UserResponse userResponse= new UserResponse(
                    user.getName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getId()
            );

            responses.add(userResponse);
        }

        return responses;
    }

    public UserResponse createStaff(StaffRequest request){

        UserResponse response= createUser(new UserRequest(
                request.getName(),
                request.getEmail(),
                request.getPassword()
        ));

        User user= userRepository.findById(response.getId()).orElseThrow();
        user.setRole(request.getRole());
        userRepository.save(user);

        response.setRole(request.getRole());

        return response;
    }
}

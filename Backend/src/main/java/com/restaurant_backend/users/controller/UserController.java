package com.restaurant_backend.users.controller;
import org.springframework.security.core.Authentication;
import com.restaurant_backend.users.dto.StaffRequest;
import com.restaurant_backend.users.dto.UserResponse;
import com.restaurant_backend.users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService= userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid StaffRequest staffRequest){
        UserResponse userResponse= userService.createStaff(staffRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication
    ) {

        String email = authentication.getName();

        UserResponse response = userService.getUserByEmail(email);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable("id") Integer Id){
        UserResponse userResponse= userService.getUserById(Id);

        return ResponseEntity.status(HttpStatus.OK).body(userResponse);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        List<UserResponse> userResponse= userService.getAllUsers();

        return ResponseEntity.status(HttpStatus.OK).body(userResponse);
    }
}

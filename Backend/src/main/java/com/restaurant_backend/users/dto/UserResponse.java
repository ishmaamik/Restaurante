package com.restaurant_backend.users.dto;

import com.restaurant_backend.users.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserResponse {

    private String name;
    private String email;
    private Role role;
    private Integer id;

}

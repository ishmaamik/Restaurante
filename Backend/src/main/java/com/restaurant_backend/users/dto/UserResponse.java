package com.restaurant_backend.users.dto;

import com.restaurant_backend.users.entity.Role;
import lombok.Data;

@Data
public class UserResponse {

    private String name;
    private String email;
    private Role role;
    private Integer id;

    public UserResponse(){

    }

    public UserResponse(String name, String email, Role role){
        this.name= name;
        this.email= email;
        this.role= role;
    }

    public UserResponse(Integer id,  String name, String email, Role role){
        this.id= id;
        this.name= name;
        this.email= email;
        this.role= role;
    }
}

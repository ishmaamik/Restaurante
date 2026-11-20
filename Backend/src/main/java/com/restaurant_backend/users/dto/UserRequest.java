package com.restaurant_backend.users.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserRequest {

    private Integer id;

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    public UserRequest(){

    }

    public UserRequest(String name, String email, String password){
        this.name= name;
        this.email= email;
        this.password= password;
    }

    public UserRequest(Integer id,  String name, String email, String password){
        this.id= id;
        this.name= name;
        this.email= email;
        this.password= password;
    }
}

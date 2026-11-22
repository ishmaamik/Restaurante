package com.restaurant_backend.menuItems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItem_RequestDTO {


    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be a positive value")
    private BigDecimal price;

    private String imageUrl;

    public MenuItem_RequestDTO(String name, BigDecimal price, String imageUrl){
        this.name= name;
        this.price= price;
        this.imageUrl= imageUrl;
    }
}

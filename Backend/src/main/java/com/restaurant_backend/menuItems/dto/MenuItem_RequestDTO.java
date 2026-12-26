package com.restaurant_backend.menuItems.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItem_RequestDTO {


    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name is too long")
    private String name;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be a positive value")
    @Digits(integer = 8, fraction = 2, message = "Price can have at most 2 decimal places")
    private BigDecimal price;

    @Size(max = 255, message = "Image URL must be 255 characters or fewer")
    private String imageUrl;

    public MenuItem_RequestDTO(String name, BigDecimal price, String imageUrl){
        this.name= name;
        this.price= price;
        this.imageUrl= imageUrl;
    }
}

package com.restaurant_backend.menuItems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MenuItem_ResponseDTO {

    private String name;

    private BigDecimal price;

    private String imageUrl;

    private boolean available;

    private Integer id;

    public MenuItem_ResponseDTO(String name, BigDecimal price, String imageUrl, boolean available){
        this.name= name;
        this.price= price;
        this.imageUrl= imageUrl;
        this.available= available;
    }
}

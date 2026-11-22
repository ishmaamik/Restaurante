package com.restaurant_backend.menuItems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItem_RequestDTO {

    @NotBlank
    private Integer id;

    @NotBlank
    private String name;

    @NotBlank
    @Positive
    private BigDecimal price;

    private String imageUrl;

    @NotBlank
    private boolean available;
}

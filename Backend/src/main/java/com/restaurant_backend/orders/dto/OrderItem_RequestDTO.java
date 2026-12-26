package com.restaurant_backend.orders.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class OrderItem_RequestDTO {

    @NotNull(message = "Menu item ID is required")
    private Integer menuItemId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    @Max(value = 100, message = "Quantity cannot be more than 100")
    private Integer quantity;
}
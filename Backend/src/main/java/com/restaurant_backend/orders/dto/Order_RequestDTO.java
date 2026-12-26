package com.restaurant_backend.orders.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class Order_RequestDTO {

    @NotNull(message = "User ID is required")
    private Integer userId;

    @Positive(message = "Table number must be positive")
    private Integer tableNumber;

    @NotEmpty(message = "An order must contain at least one item")
    @Valid
    private List<OrderItem_RequestDTO> orderItems;
}
package com.restaurant_backend.orders.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class Order_RequestDTO {

    @Positive(message = "Table number must be positive")
    private Integer tableNumber;

    @NotEmpty(message = "An order must contain at least one item")
    @Valid
    private List<OrderItem_RequestDTO> orderItems;
}
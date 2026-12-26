package com.restaurant_backend.orders.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItem_ResponseDTO {

    private String itemName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;

    public OrderItem_ResponseDTO(
            String itemName,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal subtotal
    ) {
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }
}
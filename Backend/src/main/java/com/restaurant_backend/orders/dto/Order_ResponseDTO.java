package com.restaurant_backend.orders.dto;

import com.restaurant_backend.orders.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class Order_ResponseDTO {

    private Integer id;
    private Integer userId;
    private Integer tableNumber;
    private List<OrderItem_ResponseDTO> orderItems;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order_ResponseDTO(
            Integer id,
            Integer userId,
            Integer tableNumber,
            List<OrderItem_ResponseDTO> orderItems,
            BigDecimal totalAmount,
            OrderStatus status,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.userId = userId;
        this.tableNumber = tableNumber;
        this.orderItems = orderItems;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    private String customerName;
}
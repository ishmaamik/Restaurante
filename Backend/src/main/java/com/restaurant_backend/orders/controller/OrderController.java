package com.restaurant_backend.orders.controller;

import com.restaurant_backend.orders.dto.Order_RequestDTO;
import com.restaurant_backend.orders.dto.Order_ResponseDTO;
import com.restaurant_backend.orders.entity.OrderStatus;
import com.restaurant_backend.orders.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order_ResponseDTO> createOrder(
            @Valid @RequestBody Order_RequestDTO requestDTO
    ) {

        Order_ResponseDTO response = orderService.createOrder(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order_ResponseDTO> getOrder(
            @PathVariable Integer id
    ) {

        Order_ResponseDTO response = orderService.getOrder(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<Order_ResponseDTO>> getAllOrders() {

        List<Order_ResponseDTO> response = orderService.getAllOrders();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order_ResponseDTO>> getUserOrders(
            @PathVariable Integer userId
    ) {

        List<Order_ResponseDTO> response = orderService.getUserOrders(userId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Order_ResponseDTO> updateOrderStatus(
            @PathVariable Integer id,
            @RequestParam OrderStatus status
    ) {

        Order_ResponseDTO response =
                orderService.updateOrderStatus(id, status);

        return ResponseEntity.ok(response);
    }
}
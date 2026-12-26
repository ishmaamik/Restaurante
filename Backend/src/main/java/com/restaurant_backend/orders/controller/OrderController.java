package com.restaurant_backend.orders.controller;

import com.restaurant_backend.orders.dto.Order_RequestDTO;
import com.restaurant_backend.orders.dto.Order_ResponseDTO;
import com.restaurant_backend.orders.entity.OrderStatus;
import com.restaurant_backend.orders.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create a new order
    @PostMapping
    public ResponseEntity<Order_ResponseDTO> createOrder(
            @Valid @RequestBody Order_RequestDTO requestDTO,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer userId = ((Number) jwt.getClaim("userId")).intValue();

        Order_ResponseDTO response =
                orderService.createOrder(requestDTO, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all orders (Manager and Cook)
    @GetMapping
    public ResponseEntity<List<Order_ResponseDTO>> getAllOrders() {

        List<Order_ResponseDTO> responses = orderService.getAllOrders();

        return ResponseEntity.ok(responses);
    }

    // Get the authenticated customer's orders
    @GetMapping("/my-orders")
    public ResponseEntity<List<Order_ResponseDTO>> getMyOrders(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer userId = ((Number) jwt.getClaim("userId")).intValue();

        List<Order_ResponseDTO> responses =
                orderService.getOrdersByUserId(userId);

        return ResponseEntity.ok(responses);
    }

    // Get a particular order belonging to the authenticated customer
    @GetMapping("/my-orders/{orderId}")
    public ResponseEntity<Order_ResponseDTO> getMyOrder(
            @PathVariable Integer orderId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer userId = ((Number) jwt.getClaim("userId")).intValue();

        Order_ResponseDTO response =
                orderService.getOrderById(orderId, userId);

        return ResponseEntity.ok(response);
    }

    // Update order status (Manager and Cook)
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
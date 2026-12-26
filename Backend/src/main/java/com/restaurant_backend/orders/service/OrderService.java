package com.restaurant_backend.orders.service;

import com.restaurant_backend.orders.dto.Order_RequestDTO;
import com.restaurant_backend.orders.dto.Order_ResponseDTO;
import com.restaurant_backend.orders.dto.OrderItem_RequestDTO;
import com.restaurant_backend.orders.dto.OrderItem_ResponseDTO;

import com.restaurant_backend.orders.entity.Order;
import com.restaurant_backend.orders.entity.OrderItem;
import com.restaurant_backend.orders.entity.OrderStatus;

import com.restaurant_backend.orders.repository.OrderRepository;

import com.restaurant_backend.users.entity.User;
import com.restaurant_backend.users.repository.UserRepository;

import com.restaurant_backend.menuItems.entity.MenuItem;
import com.restaurant_backend.menuItems.repository.MenuItemRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            MenuItemRepository menuItemRepository
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // Create a new order
    @Transactional
    public Order_ResponseDTO createOrder(
            Order_RequestDTO requestDTO,
            Integer authenticatedUserId
    ) {

        // Find the authenticated user
        User user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User does not exist")
                );

        // Create the order
        Order order = new Order();

        order.setUser(user);
        order.setTableNumber(requestDTO.getTableNumber());
        order.setStatus(OrderStatus.PLACED);

        List<OrderItem> orderItems = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Process every item in the request
        for (OrderItem_RequestDTO itemDTO : requestDTO.getOrderItems()) {

            // Find the corresponding menu item
            MenuItem menuItem = menuItemRepository.findById(
                    itemDTO.getMenuItemId()
            ).orElseThrow(() ->
                    new EntityNotFoundException(
                            "Menu item with ID " +
                                    itemDTO.getMenuItemId() +
                                    " does not exist"
                    )
            );

            // Don't allow ordering unavailable items
            if (!menuItem.isAvailable()) {
                throw new IllegalArgumentException(
                        menuItem.getName() + " is currently unavailable"
                );
            }

            // Create OrderItem
            OrderItem orderItem = new OrderItem(
                    menuItem,
                    itemDTO.getQuantity()
            );

            // Associate OrderItem with Order
            orderItem.setOrder(order);

            orderItems.add(orderItem);

            // Calculate subtotal
            BigDecimal subtotal = menuItem.getPrice().multiply(
                    BigDecimal.valueOf(itemDTO.getQuantity())
            );

            totalAmount = totalAmount.add(subtotal);
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        // Save the order
        Order savedOrder = orderRepository.save(order);

        return convertToDTO(savedOrder);
    }

    // Get all orders
    @Transactional(readOnly = true)
    public List<Order_ResponseDTO> getAllOrders() {

        List<Order> orders = orderRepository.findAll();

        List<Order_ResponseDTO> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(convertToDTO(order));
        }

        return responses;
    }

    // Get orders belonging to a particular user
    @Transactional(readOnly = true)
    public List<Order_ResponseDTO> getOrdersByUserId(Integer userId) {

        List<Order> orders = orderRepository.findByUser_Id(userId);

        List<Order_ResponseDTO> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(convertToDTO(order));
        }

        return responses;
    }

    // Get one order, verifying ownership
    @Transactional(readOnly = true)
    public Order_ResponseDTO getOrderById(
            Integer orderId,
            Integer authenticatedUserId
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order does not exist")
                );

        if (!order.getUser().getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException(
                    "You cannot access this order"
            );
        }

        return convertToDTO(order);
    }

    // Update order status
    @Transactional
    public Order_ResponseDTO updateOrderStatus(
            Integer orderId,
            OrderStatus newStatus
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order does not exist")
                );

        OrderStatus currentStatus = order.getStatus();

        // Prevent moving backwards or skipping statuses
        if (newStatus.ordinal() != currentStatus.ordinal() + 1) {
            throw new IllegalArgumentException(
                    "Invalid status transition: " +
                            currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        return convertToDTO(updatedOrder);
    }

    // Convert Order entity into Order_ResponseDTO
    private Order_ResponseDTO convertToDTO(Order order) {

        List<OrderItem_ResponseDTO> itemResponses = new ArrayList<>();

        for (OrderItem item : order.getOrderItems()) {

            OrderItem_ResponseDTO itemResponse =
                    new OrderItem_ResponseDTO(
                            item.getItemName(),
                            item.getUnitPrice(),
                            item.getQuantity(),
                            item.getSubtotal()
                    );

            itemResponses.add(itemResponse);
        }

        Order_ResponseDTO response = new Order_ResponseDTO(
                order.getId(),
                order.getUser().getId(),
                order.getTableNumber(),
                itemResponses,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );

        response.setCustomerName(order.getUser().getName());

        return response;
    }
}
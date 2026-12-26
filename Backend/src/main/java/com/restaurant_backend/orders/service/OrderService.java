package com.restaurant_backend.orders.service;

import com.restaurant_backend.menuItems.entity.MenuItem;
import com.restaurant_backend.menuItems.repository.MenuItemRepository;
import com.restaurant_backend.orders.dto.*;
import com.restaurant_backend.orders.entity.*;
import com.restaurant_backend.orders.repository.OrderRepository;
import com.restaurant_backend.users.entity.User;
import com.restaurant_backend.users.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public Order_ResponseDTO createOrder(Order_RequestDTO requestDTO) {

        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() ->
                        new EntityNotFoundException("User does not exist")
                );

        Order order = new Order();

        order.setUser(user);
        order.setTableNumber(requestDTO.getTableNumber());

        for (OrderItem_RequestDTO itemDTO : requestDTO.getOrderItems()) {

            MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Menu item with ID " + itemDTO.getMenuItemId() + " does not exist"
                            )
                    );

            if (!menuItem.isAvailable()) {
                throw new IllegalStateException(
                        menuItem.getName() + " is currently unavailable"
                );
            }

            OrderItem orderItem = new OrderItem(
                    menuItem,
                    itemDTO.getQuantity()
            );

            order.addOrderItem(orderItem);
        }

        order.calculateTotalAmount();

        Order savedOrder = orderRepository.save(order);

        return convertToDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    public Order_ResponseDTO getOrder(Integer id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order does not exist")
                );

        return convertToDTO(order);
    }

    @Transactional(readOnly = true)
    public List<Order_ResponseDTO> getAllOrders() {

        List<Order> orders = orderRepository.findAll();

        List<Order_ResponseDTO> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(convertToDTO(order));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<Order_ResponseDTO> getUserOrders(Integer userId) {

        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User does not exist");
        }

        List<Order> orders = orderRepository.findByUser_Id(userId);

        List<Order_ResponseDTO> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(convertToDTO(order));
        }

        return responses;
    }

    @Transactional
    public Order_ResponseDTO updateOrderStatus(
            Integer id,
            OrderStatus newStatus
    ) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order does not exist")
                );

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        return convertToDTO(updatedOrder);
    }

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

        return new Order_ResponseDTO(
                order.getId(),
                order.getUser().getId(),
                order.getTableNumber(),
                itemResponses,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
package com.restaurant_backend.orders.repository;

import com.restaurant_backend.orders.entity.Order;
import com.restaurant_backend.orders.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findByUser_Id(Integer userId);

    List<Order> findByStatus(OrderStatus status);
}
package com.restaurant_backend.payments.repository;

import com.restaurant_backend.payments.entity.Payment;
import com.restaurant_backend.payments.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    Optional<Payment> findByOrder_Id(Integer orderId);

    boolean existsByOrder_Id(Integer orderId);

    List<Payment> findByStatus(PaymentStatus status);

    List<Payment> findByOrder_User_Email(String email);
}
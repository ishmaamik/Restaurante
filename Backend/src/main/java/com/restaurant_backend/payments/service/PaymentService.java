package com.restaurant_backend.payments.service;

import com.restaurant_backend.orders.entity.Order;
import com.restaurant_backend.orders.repository.OrderRepository;

import com.restaurant_backend.payments.dto.Payment_RequestDTO;
import com.restaurant_backend.payments.dto.Payment_ResponseDTO;

import com.restaurant_backend.payments.entity.Payment;
import com.restaurant_backend.payments.entity.PaymentStatus;

import com.restaurant_backend.payments.repository.PaymentRepository;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Payment_ResponseDTO createPayment(Payment_RequestDTO requestDTO) {

        Integer orderId = requestDTO.getOrderId();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order does not exist")
                );

        requireOwner(order);

        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElse(null);

        if (payment == null) {
            payment = new Payment(order, requestDTO.getPaymentMethod());
        } else if (payment.getStatus() == PaymentStatus.FAILED) {
            payment.setPaymentMethod(requestDTO.getPaymentMethod());
            payment.setStatus(PaymentStatus.PENDING);
        } else {
            throw new EntityExistsException(
                    "Payment already exists for this order"
            );
        }

        payment.setTransactionId(requestDTO.getTransactionId());

        Payment savedPayment = paymentRepository.save(payment);

        return convertToDTO(savedPayment);
    }

    @Transactional(readOnly = true)
    public Payment_ResponseDTO getPayment(Integer id) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payment does not exist")
                );

        requireOwnerOrManager(payment.getOrder());

        return convertToDTO(payment);
    }

    @Transactional(readOnly = true)
    public List<Payment_ResponseDTO> getAllPayments() {

        List<Payment> payments = paymentRepository.findAll();

        List<Payment_ResponseDTO> responses = new ArrayList<>();

        for (Payment payment : payments) {
            responses.add(convertToDTO(payment));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public Payment_ResponseDTO getPaymentByOrderId(Integer orderId) {

        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Payment for this order does not exist"
                        )
                );

        requireOwnerOrManager(payment.getOrder());

        return convertToDTO(payment);
    }

    @Transactional
    public Payment_ResponseDTO updatePaymentStatus(
            Integer id,
            PaymentStatus newStatus
    ) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payment does not exist")
                );

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending payments can be updated"
            );
        }

        if (newStatus == PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "New payment status must be PAID or FAILED"
            );
        }

        payment.setStatus(newStatus);

        Payment updatedPayment = paymentRepository.save(payment);

        return convertToDTO(updatedPayment);
    }

    private Payment_ResponseDTO convertToDTO(Payment payment) {

        return new Payment_ResponseDTO(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getCreatedAt()
        );
    }

    private void requireOwner(Order order) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        if (!order.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("You cannot access this order");
        }
    }

    private void requireOwnerOrManager(Order order) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isManager = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

        if (!isManager) {
            requireOwner(order);
        }
    }

    @Transactional(readOnly = true)
    public List<Payment_ResponseDTO> getMyPayments() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        List<Payment_ResponseDTO> responses = new ArrayList<>();

        for (Payment payment : paymentRepository.findByOrder_User_Email(email)) {
            responses.add(convertToDTO(payment));
        }

        return responses;
    }
}
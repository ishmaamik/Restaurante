package com.restaurant_backend.payments.controller;

import com.restaurant_backend.payments.dto.Payment_RequestDTO;
import com.restaurant_backend.payments.dto.Payment_ResponseDTO;
import com.restaurant_backend.payments.entity.PaymentStatus;
import com.restaurant_backend.payments.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Create a payment
    @PostMapping
    public ResponseEntity<Payment_ResponseDTO> createPayment(
            @Valid @RequestBody Payment_RequestDTO requestDTO
    ) {

        Payment_ResponseDTO response =
                paymentService.createPayment(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment_ResponseDTO> getPayment(
            @PathVariable Integer id
    ) {

        Payment_ResponseDTO response =
                paymentService.getPayment(id);

        return ResponseEntity.ok(response);
    }

    // Get all payments
    @GetMapping
    public ResponseEntity<List<Payment_ResponseDTO>> getAllPayments() {

        List<Payment_ResponseDTO> response =
                paymentService.getAllPayments();

        return ResponseEntity.ok(response);
    }

    // Get payment by order ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment_ResponseDTO> getPaymentByOrderId(
            @PathVariable Integer orderId
    ) {

        Payment_ResponseDTO response =
                paymentService.getPaymentByOrderId(orderId);

        return ResponseEntity.ok(response);
    }

    // Update payment status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Payment_ResponseDTO> updatePaymentStatus(
            @PathVariable Integer id,
            @RequestParam PaymentStatus status
    ) {

        Payment_ResponseDTO response =
                paymentService.updatePaymentStatus(id, status);

        return ResponseEntity.ok(response);
    }

    // Get the authenticated customer's payments
    @GetMapping("/my-payments")
    public ResponseEntity<List<Payment_ResponseDTO>> getMyPayments() {

        return ResponseEntity.ok(paymentService.getMyPayments());
    }
}
package com.glenwood.ecommerce.controller;

import com.glenwood.ecommerce.dto.PaymentDTO;
import com.glenwood.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST APIs for making payments and viewing payment details.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Processes payment for an order. Confirms the order automatically
     * on success.
     * POST /api/payments
     */
    @PostMapping
    public ResponseEntity<PaymentDTO> makePayment(@Valid @RequestBody PaymentDTO paymentDTO) {
        PaymentDTO processedPayment = paymentService.makePayment(paymentDTO);
        return new ResponseEntity<>(processedPayment, HttpStatus.CREATED);
    }

    /**
     * Retrieves payment details for a given order.
     * GET /api/payments/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentDTO> getPaymentByOrderId(@PathVariable Long orderId) {
        PaymentDTO paymentDTO = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(paymentDTO);
    }
}

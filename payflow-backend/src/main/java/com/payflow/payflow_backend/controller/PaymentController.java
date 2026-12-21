
package com.payflow.payflow_backend.controller;

import com.payflow.payflow_backend.dto.CreatePaymentRequest;
import com.payflow.payflow_backend.dto.PaymentResponse;
import com.payflow.payflow_backend.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Create a new payment
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication authentication
    ) {

        String merchantEmail = authentication.getName();

        PaymentResponse response = paymentService.createPayment(
                merchantEmail,
                request,
                idempotencyKey
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get payment details by ID
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String merchantEmail = authentication.getName();

        PaymentResponse response = paymentService.getPayment(
                id,
                merchantEmail
        );

        return ResponseEntity.ok(response);
    }

    // Get merchant payment history
    @GetMapping
    public ResponseEntity<Page<PaymentResponse>> getPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {

        // Validate pagination parameters
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters. Size must be between 1 and 100."
            );
        }

        String merchantEmail = authentication.getName();

        Pageable pageable = PageRequest.of(page, size);

        Page<PaymentResponse> payments = paymentService.getPayments(
                merchantEmail,
                pageable
        );

        return ResponseEntity.ok(payments);
    }
}

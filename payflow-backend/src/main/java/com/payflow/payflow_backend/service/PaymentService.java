
package com.payflow.payflow_backend.service;

import com.payflow.payflow_backend.dto.CreatePaymentRequest;
import com.payflow.payflow_backend.dto.PaymentResponse;
import com.payflow.payflow_backend.entity.Payment;
import com.payflow.payflow_backend.entity.PaymentStatus;
import com.payflow.payflow_backend.entity.User;
import com.payflow.payflow_backend.exception.DuplicateIdempotencyKeyException;
import com.payflow.payflow_backend.exception.ResourceNotFoundException;
import com.payflow.payflow_backend.repository.PaymentRepository;
import com.payflow.payflow_backend.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            UserRepository userRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    // Create a new payment
    @Transactional
    public PaymentResponse createPayment(
            String merchantEmail,
            CreatePaymentRequest request,
            String idempotencyKey
    ) {

        // Find authenticated merchant
        User merchant = userRepository.findByEmail(merchantEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        // Check whether this idempotency key was already used
        var existingPayment = paymentRepository
                .findByMerchantAndIdempotencyKey(
                        merchant,
                        idempotencyKey
                );

        if (existingPayment.isPresent()) {

            Payment existing = existingPayment.get();

            // Check whether the repeated request has identical details
            boolean sameRequest =
                    existing.getAmount().equals(request.getAmount())
                    && existing.getCurrency().equals(request.getCurrency())
                    && existing.getPaymentMethod().equals(request.getPaymentMethod())
                    && Objects.equals(
                            existing.getCustomerReference(),
                            request.getCustomerReference()
                    );

            if (!sameRequest) {
                throw new DuplicateIdempotencyKeyException(
                        "Idempotency key already used with different payment details"
                );
            }

            // Return original payment
            return new PaymentResponse(existing);
        }

        // Create payment entity
        Payment payment = new Payment();

        payment.setMerchant(merchant);
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setCustomerReference(request.getCustomerReference());
        payment.setIdempotencyKey(idempotencyKey);
        payment.setStatus(PaymentStatus.CREATED);

        // Save payment in MySQL
        Payment savedPayment = paymentRepository.save(payment);

        return new PaymentResponse(savedPayment);
    }

    // Get a specific payment belonging to the merchant
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(
            Long paymentId,
            String merchantEmail
    ) {

        User merchant = userRepository.findByEmail(merchantEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        Payment payment = paymentRepository
                .findByIdAndMerchant(paymentId, merchant)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return new PaymentResponse(payment);
    }

    // Get paginated payment history for the merchant
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPayments(
            String merchantEmail,
            Pageable pageable
    ) {

        User merchant = userRepository.findByEmail(merchantEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Merchant not found"));

        return paymentRepository
                .findAllByMerchant(merchant, pageable)
                .map(PaymentResponse::new);
    }
}

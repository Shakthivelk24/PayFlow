
package com.payflow.payflow_backend.repository;

import com.payflow.payflow_backend.entity.Payment;
import com.payflow.payflow_backend.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdAndMerchant(Long id, User merchant);

    Optional<Payment> findByMerchantAndIdempotencyKey(
            User merchant,
            String idempotencyKey
    );

    Page<Payment> findAllByMerchant(User merchant, Pageable pageable);

}

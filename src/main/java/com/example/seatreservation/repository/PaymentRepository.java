
package com.example.seatreservation.repository;

import com.example.seatreservation.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdempotencyKey(
            String idempotencyKey);

    Optional<Payment> findByGatewayPaymentId(
            String gatewayPaymentId);
}
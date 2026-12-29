
package com.example.seatreservation.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import com.example.seatreservation.dto.PaymentRequest;
import com.example.seatreservation.dto.PaymentResponse;
import com.example.seatreservation.entity.Payment;
import com.example.seatreservation.entity.Reservation;
import com.example.seatreservation.enums.PaymentStatus;
import com.example.seatreservation.enums.ReservationStatus;
import com.example.seatreservation.repository.PaymentRepository;
import com.example.seatreservation.repository.ReservationRepository;
import com.example.seatreservation.dto.GatewayOrderResponse;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final RazorpayOrderService razorpayOrderService;

    @Value("${razorpay.key-id}")
    private String keyId;

    public PaymentService(
            PaymentRepository paymentRepository,
            ReservationRepository reservationRepository,
            RazorpayOrderService razorpayOrderService) {

        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
        this.razorpayOrderService = razorpayOrderService;
    }

    public PaymentResponse createPayment(
            PaymentRequest request) {

        String key = request.getIdempotencyKey();

        // 1. Check for an existing payment
        var existingPayment =
                paymentRepository.findByIdempotencyKey(key);

        if (existingPayment.isPresent()) {
            return returnExistingPayment(
                    existingPayment.get(),
                    request.getReservationId());
        }

        // 2. Find reservation
        Reservation reservation =
                reservationRepository.findById(
                                request.getReservationId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Reservation not found"));

        // 3. Validate reservation status
        if (reservation.getStatus()
                != ReservationStatus.PENDING_PAYMENT) {

            throw new IllegalStateException(
                    "Reservation is not eligible for payment");
        }

        // 4. Create payment record
        Payment payment = new Payment();

        payment.setReservation(reservation);
        payment.setAmount(new BigDecimal("500.00"));
        payment.setCurrency("INR");
        payment.setIdempotencyKey(key);
        payment.setStatus(PaymentStatus.CREATED);

        // 5. Save and flush immediately
        try {
            Payment savedPayment =
                    paymentRepository.saveAndFlush(payment);

            return toResponse(savedPayment);

        } catch (DataIntegrityViolationException ex) {

            // Another request may have inserted this key
            var duplicate =
                    paymentRepository.findByIdempotencyKey(key);

            if (duplicate.isPresent()) {
                return returnExistingPayment(
                        duplicate.get(),
                        request.getReservationId());
            }

            // It was some other database constraint failure
            throw ex;
        }
    }

    private PaymentResponse returnExistingPayment(
            Payment payment,
            Long requestedReservationId) {

        if (!payment.getReservation().getId()
                .equals(requestedReservationId)) {

            throw new IllegalStateException(
                    "Idempotency key belongs to another reservation");
        }

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getReservation().getId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus()
        );
    }


    public GatewayOrderResponse createGatewayOrder(
            Long paymentId) {

        // 1. Find our internal payment record
        Payment payment =
                paymentRepository.findById(paymentId)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Payment not found"));

        // 2. If gateway order already exists,
        // return the existing order
        if (payment.getGatewayOrderId() != null) {

            return buildGatewayResponse(payment);
        }

        // 3. Validate payment status
        if (payment.getStatus() != PaymentStatus.CREATED) {

            throw new IllegalStateException(
                    "Payment is not eligible for order creation");
        }

        // 4. Create order with Razorpay
        String gatewayOrderId =
                razorpayOrderService.createOrder(payment);

        // 5. Save gateway order ID in MySQL
        payment.setGatewayOrderId(gatewayOrderId);

        paymentRepository.save(payment);

        // 6. Return checkout details
        return buildGatewayResponse(payment);
    }

    private GatewayOrderResponse buildGatewayResponse(
            Payment payment) {

        long amountInPaise =
                payment.getAmount()
                        .multiply(new BigDecimal("100"))
                        .longValueExact();

        return new GatewayOrderResponse(
                payment.getId(),
                payment.getGatewayOrderId(),
                amountInPaise,
                payment.getCurrency(),
                keyId
        );
    }
}

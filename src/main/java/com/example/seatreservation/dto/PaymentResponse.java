
package com.example.seatreservation.dto;

import com.example.seatreservation.enums.PaymentStatus;

import java.math.BigDecimal;

public class PaymentResponse {

    private Long paymentId;
    private Long reservationId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;

    public PaymentResponse(
            Long paymentId,
            Long reservationId,
            BigDecimal amount,
            String currency,
            PaymentStatus status) {

        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}

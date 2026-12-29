
package com.example.seatreservation.dto;

public class GatewayOrderResponse {

    private Long paymentId;
    private String gatewayOrderId;
    private Long amount;
    private String currency;
    private String keyId;

    public GatewayOrderResponse(
            Long paymentId,
            String gatewayOrderId,
            Long amount,
            String currency,
            String keyId) {

        this.paymentId = paymentId;
        this.gatewayOrderId = gatewayOrderId;
        this.amount = amount;
        this.currency = currency;
        this.keyId = keyId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getGatewayOrderId() {
        return gatewayOrderId;
    }

    public Long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getKeyId() {
        return keyId;
    }
}
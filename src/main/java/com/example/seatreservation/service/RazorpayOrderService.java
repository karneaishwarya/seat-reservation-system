
package com.example.seatreservation.service;

import com.example.seatreservation.entity.Payment;
import com.example.seatreservation.enums.PaymentStatus;
import com.example.seatreservation.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;

@Service
public class RazorpayOrderService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;

    @Value("${razorpay.key-id}")
    private String keyId;

    public RazorpayOrderService(
            RazorpayClient razorpayClient,
            PaymentRepository paymentRepository) {

        this.razorpayClient = razorpayClient;
        this.paymentRepository = paymentRepository;
    }

    public String createOrder(Payment payment) {

        // 1. Convert rupees to paise
        long amountInPaise =
                payment.getAmount()
                        .multiply(new BigDecimal("100"))
                        .longValueExact();

        // 2. Prepare order request
        JSONObject orderRequest = new JSONObject();

        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", payment.getCurrency());

        orderRequest.put(
                "receipt",
                "payment-" + payment.getId()
        );

        // 3. Create order with Razorpay
        try {
            Order order =
                    razorpayClient.orders.create(orderRequest);

            // 4. Return Razorpay order ID
            return order.get("id").toString();

        } catch (RazorpayException ex) {

            throw new RuntimeException(
                    "Unable to create Razorpay order",
                    ex
            );
        }
    }
}

package com.example.seatreservation.controller;

import com.example.seatreservation.dto.GatewayOrderResponse;
import com.example.seatreservation.dto.PaymentRequest;
import com.example.seatreservation.dto.PaymentResponse;
import com.example.seatreservation.service.PaymentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
           @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                paymentService.createPayment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PostMapping("/{paymentId}/gateway-order")
    public ResponseEntity<GatewayOrderResponse> createGatewayOrder(
            @PathVariable Long paymentId) {

        GatewayOrderResponse response =
                paymentService.createGatewayOrder(paymentId);

        return ResponseEntity.ok(response);
    }
}

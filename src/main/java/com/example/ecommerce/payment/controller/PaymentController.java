
package com.example.ecommerce.payment.controller;

import com.example.ecommerce.payment.dto.PaymentDTO;
import com.example.ecommerce.payment.entity.PaymentMethod;
import com.example.ecommerce.payment.entity.PaymentStatus;
import com.example.ecommerce.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDTO createPayment(
            @PathVariable UUID orderId,
            @RequestParam Long userId,
            @RequestParam PaymentMethod paymentMethod
    ) {
        return paymentService.createPayment(
                orderId,
                userId,
                paymentMethod
        );
    }

    @GetMapping("/orders/{orderId}")
    public List<PaymentDTO> getPaymentsByOrderId(
            @PathVariable UUID orderId,
            @RequestParam Long userId
    ) {
        return paymentService.getPaymentsByOrderId(orderId, userId);
    }

    @GetMapping("/{paymentId}")
    public PaymentDTO getPaymentById(
            @PathVariable UUID paymentId,
            @RequestParam Long userId
    ) {
        return paymentService.getPaymentById(paymentId, userId);
    }

    @GetMapping("/status/{status}")
    public List<PaymentDTO> getPaymentsByStatus(
            @PathVariable PaymentStatus status
    ) {
        return paymentService.getPaymentsByStatus(status);
    }
}


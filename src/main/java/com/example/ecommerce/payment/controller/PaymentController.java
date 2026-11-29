
package com.example.ecommerce.payment.controller;

import com.example.ecommerce.payment.dto.PaymentDTO;
import com.example.ecommerce.payment.entity.PaymentMethod;
import com.example.ecommerce.payment.entity.PaymentStatus;
import com.example.ecommerce.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID orderId,
            @RequestParam PaymentMethod paymentMethod
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return paymentService.createPayment(
                orderId,
                userId,
                paymentMethod
        );
    }

    @GetMapping("/orders/{orderId}")
    public List<PaymentDTO> getPaymentsByOrderId(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID orderId
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return paymentService.getPaymentsByOrderId(orderId, userId);
    }

    @GetMapping("/{paymentId}")
    public PaymentDTO getPaymentById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID paymentId
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return paymentService.getPaymentById(paymentId, userId);
    }

    @GetMapping("/status/{status}")
    public List<PaymentDTO> getPaymentsByStatus(
            @PathVariable PaymentStatus status
    ) {
        return paymentService.getPaymentsByStatus(status);
    }
}

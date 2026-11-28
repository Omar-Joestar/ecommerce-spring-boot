
package com.example.ecommerce.payment.service;

import com.example.ecommerce.order.entity.OrderEntity;
import com.example.ecommerce.order.repository.OrderRepository;
import com.example.ecommerce.payment.dto.PaymentDTO;
import com.example.ecommerce.payment.entity.PaymentEntity;
import com.example.ecommerce.payment.entity.PaymentMethod;
import com.example.ecommerce.payment.entity.PaymentStatus;
import com.example.ecommerce.payment.mapper.PaymentMapper;
import com.example.ecommerce.payment.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final OrderRepository orderRepository;

    // Create a payment for an existing order
    @Transactional
    public PaymentDTO createPayment(
            UUID orderId,
            Long userId,
            PaymentMethod paymentMethod
    ) {

        if (orderId == null || userId == null || paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Order ID, user ID, and payment method are required"
            );
        }

        OrderEntity order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + orderId
                ));

        PaymentEntity payment = new PaymentEntity();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency("USD");
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.PENDING);

        PaymentEntity savedPayment = paymentRepository.save(payment);

        return paymentMapper.toDTO(savedPayment);
    }

    // Get all payments belonging to an order
    @Transactional(readOnly = true)
    public List<PaymentDTO> getPaymentsByOrderId(
            UUID orderId,
            Long userId
    ) {

        orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + orderId
                ));

        List<PaymentEntity> payments =
                paymentRepository.findByOrderId(orderId);

        return paymentMapper.toDTOList(payments);
    }

    // Get one payment belonging to a customer's order
    @Transactional(readOnly = true)
    public PaymentDTO getPaymentById(UUID paymentId, Long userId) {

        PaymentEntity payment = paymentRepository
                .findByIdAndOrderUserId(paymentId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment not found: " + paymentId
                ));

        return paymentMapper.toDTO(payment);
    }

    // Get all payments with a specific status
    @Transactional(readOnly = true)
    public List<PaymentDTO> getPaymentsByStatus(PaymentStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Payment status is required"
            );
        }

        List<PaymentEntity> payments =
                paymentRepository.findByStatus(status);

        return paymentMapper.toDTOList(payments);
    }
}


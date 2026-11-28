
package com.example.ecommerce.payment.repository;

import com.example.ecommerce.payment.entity.PaymentEntity;
import com.example.ecommerce.payment.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentEntity, UUID> {

    List<PaymentEntity> findByOrderId(UUID orderId);

    Optional<PaymentEntity> findByIdAndOrderUserId(UUID paymentId, Long userId);

    List<PaymentEntity> findByStatus(PaymentStatus status);
}


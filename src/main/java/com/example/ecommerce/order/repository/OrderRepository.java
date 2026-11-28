
package com.example.ecommerce.order.repository;

import com.example.ecommerce.order.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

    List<OrderEntity> findByUserId(Long userId);

    Optional<OrderEntity> findByIdAndUserId(UUID orderId, Long userId);
}


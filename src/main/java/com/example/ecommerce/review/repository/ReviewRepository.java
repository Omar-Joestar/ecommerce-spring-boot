
package com.example.ecommerce.review.repository;

import com.example.ecommerce.review.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<ReviewEntity, UUID> {

    List<ReviewEntity> findByProductId(UUID productId);

    List<ReviewEntity> findByUserId(Long userId);

    Optional<ReviewEntity> findByIdAndUserId(UUID id, Long userId);

    Optional<ReviewEntity> findByUserIdAndProductId(Long userId, UUID productId);

    boolean existsByUserIdAndProductId(Long userId, UUID productId);
}

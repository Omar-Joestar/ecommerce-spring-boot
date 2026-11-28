
package com.example.ecommerce.review.service;

import com.example.ecommerce.catalog.dto.ProductDTO;
import com.example.ecommerce.catalog.service.ProductService;
import com.example.ecommerce.review.dto.ReviewDTO;
import com.example.ecommerce.review.entity.ReviewEntity;
import com.example.ecommerce.review.mapper.ReviewMapper;
import com.example.ecommerce.review.repository.ReviewRepository;
import com.example.ecommerce.user.entity.UserEntity;
import com.example.ecommerce.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final UserService userService;
    private final ProductService productService;

    @Transactional
    public ReviewDTO createReview(Long userId, ReviewDTO reviewDTO) {

        if (userId == null || reviewDTO == null) {
            throw new IllegalArgumentException("User ID and review are required");
        }

        if (reviewDTO.getRating() == null
                || reviewDTO.getRating() < 1
                || reviewDTO.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        if (reviewDTO.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        UserEntity user = userService.getUserById(userId);

        ProductDTO product = productService.getProductById(reviewDTO.getProductId());

        if (reviewRepository.existsByUserIdAndProductId(
                userId, reviewDTO.getProductId())) {
            throw new IllegalStateException("You have already reviewed this product");
        }

        ReviewEntity review = reviewMapper.toEntity(reviewDTO);
        review.setId(null);
        review.setUserId(user.getId());
        review.setProductId(product.getId());

        return reviewMapper.toDTO(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewDTO> getReviewsByProductId(UUID productId) {

        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        productService.getProductById(productId);

        return reviewMapper.toDTOList(
                reviewRepository.findByProductId(productId)
        );
    }

    @Transactional(readOnly = true)
    public List<ReviewDTO> getReviewsByUserId(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        userService.getUserById(userId);

        return reviewMapper.toDTOList(
                reviewRepository.findByUserId(userId)
        );
    }

    @Transactional
    public ReviewDTO updateReview(UUID reviewId, Long userId, ReviewDTO reviewDTO) {

        if (reviewId == null || userId == null || reviewDTO == null) {
            throw new IllegalArgumentException("Review ID, user ID and review are required");
        }

        if (reviewDTO.getRating() == null
                || reviewDTO.getRating() < 1
                || reviewDTO.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        ReviewEntity review = reviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));

        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());

        return reviewMapper.toDTO(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(UUID reviewId, Long userId) {

        if (reviewId == null || userId == null) {
            throw new IllegalArgumentException("Review ID and user ID are required");
        }

        ReviewEntity review = reviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));

        reviewRepository.delete(review);
    }
}


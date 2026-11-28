
package com.example.ecommerce.review.controller;

import com.example.ecommerce.review.dto.ReviewDTO;
import com.example.ecommerce.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/{userId}")
    public ReviewDTO createReview(
            @PathVariable Long userId,
            @Valid @RequestBody ReviewDTO reviewDTO) {
        return reviewService.createReview(userId, reviewDTO);
    }

    @GetMapping("/product/{productId}")
    public List<ReviewDTO> getReviewsByProduct(
            @PathVariable UUID productId) {
        return reviewService.getReviewsByProductId(productId);
    }

    @GetMapping("/user/{userId}")
    public List<ReviewDTO> getReviewsByUser(
            @PathVariable Long userId) {
        return reviewService.getReviewsByUserId(userId);
    }

    @PutMapping("/{userId}/{reviewId}")
    public ReviewDTO updateReview(
            @PathVariable Long userId,
            @PathVariable UUID reviewId,
            @Valid @RequestBody ReviewDTO reviewDTO) {
        return reviewService.updateReview(reviewId, userId, reviewDTO);
    }

    @DeleteMapping("/{userId}/{reviewId}")
    public void deleteReview(
            @PathVariable Long userId,
            @PathVariable UUID reviewId) {
        reviewService.deleteReview(reviewId, userId);
    }
}

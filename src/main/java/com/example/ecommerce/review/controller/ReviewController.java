
package com.example.ecommerce.review.controller;

import com.example.ecommerce.review.dto.ReviewDTO;
import com.example.ecommerce.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ReviewDTO createReview(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ReviewDTO reviewDTO) {

        Long userId = Long.valueOf(jwt.getSubject());
        return reviewService.createReview(userId, reviewDTO);
    }

    @GetMapping("/product/{productId}")
    public List<ReviewDTO> getReviewsByProduct(
            @PathVariable UUID productId) {
        return reviewService.getReviewsByProductId(productId);
    }

    @GetMapping("/user")
    public List<ReviewDTO> getReviewsByUser(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());
        return reviewService.getReviewsByUserId(userId);
    }

    @PutMapping("/{reviewId}")
    public ReviewDTO updateReview(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID reviewId,
            @Valid @RequestBody ReviewDTO reviewDTO) {

        Long userId = Long.valueOf(jwt.getSubject());
        return reviewService.updateReview(reviewId, userId, reviewDTO);
    }

    @DeleteMapping("/{reviewId}")
    public void deleteReview(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID reviewId) {

        Long userId = Long.valueOf(jwt.getSubject());
        reviewService.deleteReview(reviewId, userId);
    }
}

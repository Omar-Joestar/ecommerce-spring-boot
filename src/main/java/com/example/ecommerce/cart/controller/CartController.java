
package com.example.ecommerce.cart.controller;

import com.example.ecommerce.cart.dto.CartDTO;
import com.example.ecommerce.cart.dto.CartItemDTO;
import com.example.ecommerce.cart.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public CartDTO createCart(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return cartService.createCart(userId);
    }

    @GetMapping
    public CartDTO getCart(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return cartService.getCartByUserId(userId);
    }

    @PostMapping("/items")
    public CartDTO addItem(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CartItemDTO itemDTO
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return cartService.addItem(userId, itemDTO);
    }

    @PutMapping("/items/{productId}")
    public CartDTO updateItemQuantity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID productId,
            @RequestParam @Positive Integer quantity
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return cartService.updateItemQuantity(userId, productId, quantity);
    }

    @DeleteMapping("/items/{productId}")
    public CartDTO removeItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID productId
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return cartService.removeItem(userId, productId);
    }

    @DeleteMapping("/items")
    public void clearCart(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        cartService.clearCart(userId);
    }
}

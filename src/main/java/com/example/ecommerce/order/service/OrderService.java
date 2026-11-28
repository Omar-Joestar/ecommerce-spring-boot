
package com.example.ecommerce.order.service;

import com.example.ecommerce.cart.dto.CartDTO;
import com.example.ecommerce.cart.dto.CartItemDTO;
import com.example.ecommerce.cart.service.CartService;
import com.example.ecommerce.catalog.dto.ProductDTO;
import com.example.ecommerce.catalog.service.ProductService;
import com.example.ecommerce.inventory.dto.InventoryDTO;
import com.example.ecommerce.inventory.service.InventoryService;
import com.example.ecommerce.order.dto.OrderDTO;
import com.example.ecommerce.order.entity.OrderEntity;
import com.example.ecommerce.order.entity.OrderItemEntity;
import com.example.ecommerce.order.entity.OrderStatus;
import com.example.ecommerce.order.mapper.OrderMapper;
import com.example.ecommerce.order.repository.OrderRepository;
import com.example.ecommerce.user.entity.UserEntity;
import com.example.ecommerce.user.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final UserService userService;
    private final CartService cartService;
    private final ProductService productService;
    private final InventoryService inventoryService;

    @Transactional
    public OrderDTO createOrder(Long userId) {

        CartDTO cart = cartService.getCartByUserId(userId);

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot create an order from an empty cart"
            );
        }

        UserEntity user = userService.getUserById(userId);

        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setItems(new ArrayList<>());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemDTO cartItem : cart.getItems()) {

            ProductDTO product =
                    productService.getProductById(cartItem.getProductId());

            InventoryDTO inventory =
                    inventoryService.getInventoryByProductId(
                            cartItem.getProductId()
                    );

            if (inventory.getQuantity() < cartItem.getQuantity()) {
                throw new IllegalStateException(
                        "Insufficient stock for product: "
                                + product.getName()
                );
            }

            inventoryService.removeStock(
                    cartItem.getProductId(),
                    cartItem.getQuantity()
            );

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(subtotal);

            order.getItems().add(orderItem);

            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalAmount(totalAmount);

        OrderEntity savedOrder = orderRepository.save(order);

        cartService.clearCart(userId);

        return orderMapper.toDTO(savedOrder);
    }

    @Transactional
    public OrderDTO getOrderById(UUID orderId, Long userId) {

        OrderEntity order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + orderId
                ));

        return orderMapper.toDTO(order);
    }

    @Transactional
    public List<OrderDTO> getOrdersByUserId(Long userId) {

        List<OrderEntity> orders = orderRepository.findByUserId(userId);

        return orders.stream()
                .map(orderMapper::toDTO)
                .toList();
    }
}

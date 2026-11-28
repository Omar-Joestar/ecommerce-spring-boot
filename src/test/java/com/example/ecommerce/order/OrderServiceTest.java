
package com.example.ecommerce.order;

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
import com.example.ecommerce.order.service.OrderService;
import com.example.ecommerce.user.entity.UserEntity;
import com.example.ecommerce.user.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private UserService userService;

    @Mock
    private CartService cartService;

    @Mock
    private ProductService productService;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private OrderService orderService;

    private Long userId;
    private UUID productId;
    private UUID orderId;

    private UserEntity user;
    private CartDTO cart;
    private ProductDTO product;
    private InventoryDTO inventory;
    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {

        userId = 1L;
        productId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        user = new UserEntity();
        user.setId(userId);

        CartItemDTO cartItem = new CartItemDTO();
        cartItem.setProductId(productId);
        cartItem.setQuantity(2);

        cart = new CartDTO();
        cart.setUserId(userId);
        cart.setItems(List.of(cartItem));

        product = new ProductDTO();
        product.setId(productId);
        product.setName("Samsung Galaxy S25");
        product.setPrice(new BigDecimal("850.00"));

        inventory = new InventoryDTO();
        inventory.setProductId(productId);
        inventory.setQuantity(10);

        orderDTO = new OrderDTO();
        orderDTO.setId(orderId);
        orderDTO.setUserId(userId);
        orderDTO.setTotalAmount(new BigDecimal("1700.00"));
        orderDTO.setStatus(OrderStatus.PENDING);
    }

    // 1. Successfully create an order

    @Test
    void createOrder_shouldCreateOrderSuccessfully() {

        when(cartService.getCartByUserId(userId)).thenReturn(cart);
        when(userService.getUserById(userId)).thenReturn(user);
        when(productService.getProductById(productId)).thenReturn(product);
        when(inventoryService.getInventoryByProductId(productId))
                .thenReturn(inventory);

        when(orderRepository.save(any(OrderEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderMapper.toDTO(any(OrderEntity.class)))
                .thenReturn(orderDTO);

        OrderDTO result = orderService.createOrder(userId);

        assertNotNull(result);
        assertEquals(new BigDecimal("1700.00"), result.getTotalAmount());
        assertEquals(OrderStatus.PENDING, result.getStatus());

        verify(inventoryService).removeStock(productId, 2);
        verify(orderRepository).save(any(OrderEntity.class));
        verify(cartService).clearCart(userId);
    }

    // 2. Reject an empty cart

    @Test
    void createOrder_shouldThrowExceptionWhenCartIsEmpty() {

        cart.setItems(List.of());

        when(cartService.getCartByUserId(userId)).thenReturn(cart);

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrder(userId)
        );

        verify(orderRepository, never()).save(any());
        verify(inventoryService, never()).removeStock(any(), anyInt());
        verify(cartService, never()).clearCart(any());
    }

    // 3. Reject insufficient inventory

    @Test
    void createOrder_shouldThrowExceptionWhenStockIsInsufficient() {

        inventory.setQuantity(1);

        when(cartService.getCartByUserId(userId)).thenReturn(cart);
        when(userService.getUserById(userId)).thenReturn(user);
        when(productService.getProductById(productId)).thenReturn(product);
        when(inventoryService.getInventoryByProductId(productId))
                .thenReturn(inventory);

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrder(userId)
        );

        verify(inventoryService, never()).removeStock(any(), anyInt());
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clearCart(any());
    }

    // 4. Successfully retrieve an order

    @Test
    void getOrderById_shouldReturnOrderSuccessfully() {

        OrderEntity order = new OrderEntity();
        order.setId(orderId);
        order.setUser(user);

        when(orderRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.of(order));

        when(orderMapper.toDTO(order)).thenReturn(orderDTO);

        OrderDTO result = orderService.getOrderById(orderId, userId);

        assertNotNull(result);
        assertEquals(orderId, result.getId());
        assertEquals(userId, result.getUserId());

        verify(orderRepository).findByIdAndUserId(orderId, userId);
    }

    // 5. Throw exception when order does not exist

    @Test
    void getOrderById_shouldThrowExceptionWhenOrderDoesNotExist() {

        when(orderRepository.findByIdAndUserId(orderId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.getOrderById(orderId, userId)
        );

        verify(orderMapper, never()).toDTO(any(OrderEntity.class));
    }

    // 6. Successfully retrieve all customer orders

    @Test
    void getOrdersByUserId_shouldReturnCustomerOrders() {

        OrderEntity order = new OrderEntity();
        order.setId(orderId);
        order.setUser(user);

        when(orderRepository.findByUserId(userId))
                .thenReturn(List.of(order));

        when(orderMapper.toDTO(order)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getOrdersByUserId(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(orderId, result.get(0).getId());

        verify(orderRepository).findByUserId(userId);
    }
}


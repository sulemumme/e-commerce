package com.spring.ecommerce.service;

import com.spring.ecommerce.entity.CartItem;
import com.spring.ecommerce.entity.Order;
import com.spring.ecommerce.entity.OrderItem;
import com.spring.ecommerce.repository.CartRepository;
import com.spring.ecommerce.repository.OrderItemRepository;
import com.spring.ecommerce.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Transactional
    public Order placeOrder(Long userId) {

        List<CartItem> cartItems = cartRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;

        // Create order first
        Order order = Order.builder()
                .user(cartItems.get(0).getUser())
                .orderDate(LocalDateTime.now())
                .totalAmount(BigDecimal.ZERO)
                .build();

        order = orderRepository.save(order);

        // Process each cart item
        for (CartItem cartItem : cartItems) {

            BigDecimal price = cartItem.getProduct().getPrice();
            BigDecimal qty = BigDecimal.valueOf(cartItem.getQuantity());

            BigDecimal itemTotal = price.multiply(qty);
            total = total.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .price(price)
                    .build();

            orderItemRepository.save(orderItem);
        }

        // Set final total amount
        order.setTotalAmount(total);
        orderRepository.save(order);

        // Clear cart
        cartRepository.deleteAll(cartItems);

        return order;
    }
}
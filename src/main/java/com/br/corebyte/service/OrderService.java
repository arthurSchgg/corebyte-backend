package com.br.corebyte.service;

import com.br.corebyte.dto.order.OrderItemResponseDTO;
import com.br.corebyte.dto.order.OrderResponseDTO;
import com.br.corebyte.entity.*;
import com.br.corebyte.enums.OrderStatus;
import com.br.corebyte.exception.cartException.CartNotFoundException;
import com.br.corebyte.exception.cartException.EmptyCartException;
import com.br.corebyte.exception.cartException.InsufficientStockException;
import com.br.corebyte.exception.productException.ProductNotFoundException;
import com.br.corebyte.exception.userException.UserNotFoundException;
import com.br.corebyte.repository.CartRepository;
import com.br.corebyte.repository.OrderRepository;
import com.br.corebyte.repository.ProductRepository;
import com.br.corebyte.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponseDTO checkout(UUID userId, UUID requestId) {

        User user = userRepository
                .findActiveByIdForUpdate(userId)
                .orElseThrow(
                        () -> new UserNotFoundException(userId)
                );

        // The locked user row serializes checkouts for the same account.
        // A retry with the same request ID returns the original order.
        var existing = orderRepository.findByUserIdAndRequestId(userId, requestId);
        if (existing.isPresent()) {
            return toResponseDTO(existing.get());
        }

        Cart cart = cartRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(
                        () -> new CartNotFoundException(userId)
                );

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException();
        }

        Order order = new Order();
        order.setUser(user);
        order.setRequestId(requestId);
        order.setStatus(OrderStatus.PLACED);

        BigDecimal total = BigDecimal.ZERO;

        List<CartItem> cartItems = cart.getItems()
                .stream()
                .sorted(Comparator.comparing(
                        item -> item.getProduct().getId()
                ))
                .toList();

        for (CartItem cartItem : cartItems) {

            UUID productId =
                    cartItem.getProduct().getId();

            Product product = productRepository
                    .findByIdForUpdate(productId)
                    .orElseThrow(
                            () -> new ProductNotFoundException(productId)
                    );

            int quantity = cartItem.getQuantity();

            if (quantity <= 0) {
                throw new IllegalStateException(
                        "Invalid cart item quantity"
                );
            }

            if (product.getStock() < quantity) {
                throw new InsufficientStockException(
                        product.getName(),
                        product.getStock(),
                        quantity
                );
            }

            product.setStock(
                    product.getStock() - quantity
            );

            BigDecimal unitPrice = product.getPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(quantity);
            orderItem.setSubtotal(subtotal);

            order.addItem(orderItem);

            total = total.add(subtotal);
        }

        order.setTotal(total);

        Order savedOrder = orderRepository.save(order);

        cart.getItems().clear();

        return toResponseDTO(savedOrder);
    }

    @Transactional
    public List<OrderResponseDTO> listByUser(
            UUID userId
    ) {

        userRepository.findByIdAndActiveTrue(userId)
                .orElseThrow(
                        () -> new UserNotFoundException(userId)
                );

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private OrderResponseDTO toResponseDTO(Order order) {

        List<OrderItemResponseDTO> items =
                order.getItems().stream()
                        .map(item -> new OrderItemResponseDTO(
                                item.getProduct().getId(),
                                item.getProductName(),
                                item.getUnitPrice(),
                                item.getQuantity(),
                                item.getSubtotal()
                        ))
                        .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getStatus(),
                order.getTotal(),
                order.getCreatedAt(),
                items
        );
    }

}

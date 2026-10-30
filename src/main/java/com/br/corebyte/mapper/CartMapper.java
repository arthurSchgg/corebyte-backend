package com.br.corebyte.mapper;

import com.br.corebyte.dto.cart.CartItemResponseDTO;
import com.br.corebyte.dto.cart.CartResponseDTO;
import com.br.corebyte.entity.Cart;
import com.br.corebyte.entity.CartItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {

    public CartItemResponseDTO toItemResponseDTO(CartItem item) {
        BigDecimal unitPrice = item.getProduct().getPrice();

        BigDecimal subTotal = unitPrice.multiply(
                BigDecimal.valueOf(item.getQuantity())
        );

        return new CartItemResponseDTO(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getImageUrl(),
                unitPrice,
                item.getQuantity(),
                subTotal
        );
    }

    public CartResponseDTO toResponseDTO(Cart cart) {

        List<CartItemResponseDTO> items = cart.getItems()
                .stream()
                .map(this::toItemResponseDTO)
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponseDTO(
                cart.getId(),
                cart.getUser().getId(),
                cart.getCreatedAt(),
                items,
                total
        );
    }
}

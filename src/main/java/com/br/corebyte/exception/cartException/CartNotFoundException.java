package com.br.corebyte.exception.cartException;

import java.util.UUID;

public class CartNotFoundException extends RuntimeException {
    public CartNotFoundException(UUID userId) {
        super("Cart not found for user ID: " + userId);
    }
}

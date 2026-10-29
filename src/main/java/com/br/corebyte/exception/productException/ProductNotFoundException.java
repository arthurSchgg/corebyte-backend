package com.br.corebyte.exception.productException;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(UUID id) {
        super("Product not found with the id: " + id);
    }

    public ProductNotFoundException(String name) {
        super("Product not found with the name: " + name);
    }
}

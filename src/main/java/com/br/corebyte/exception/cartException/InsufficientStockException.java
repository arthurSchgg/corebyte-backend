package com.br.corebyte.exception.cartException;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(
            String productName,
            int availableStock,
            int requestedQuantity) {

        super("Insufficient stock for product: " + productName
                + ". Available: " + availableStock
                + ", requested: " + requestedQuantity);
    }
}

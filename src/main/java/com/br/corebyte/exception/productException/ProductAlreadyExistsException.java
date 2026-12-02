package com.br.corebyte.exception.productException;

public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String name) {
        super("There is already a product registered with that name: " + name);
    }
}

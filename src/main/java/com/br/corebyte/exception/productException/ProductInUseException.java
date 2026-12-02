package com.br.corebyte.exception.productException;

import java.util.UUID;

public class ProductInUseException extends RuntimeException {

    public ProductInUseException(UUID id) {
        super("Product with ID " + id + " is being used and cannot be deleted");
    }
}

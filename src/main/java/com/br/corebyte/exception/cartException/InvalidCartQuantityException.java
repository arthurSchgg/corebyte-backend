package com.br.corebyte.exception.cartException;

public class InvalidCartQuantityException extends RuntimeException {

    public InvalidCartQuantityException() {
        super("Cart quantity exceeds the supported limit");
    }
}

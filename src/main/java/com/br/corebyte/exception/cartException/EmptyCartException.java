package com.br.corebyte.exception.cartException;

public class EmptyCartException extends RuntimeException {

    public EmptyCartException() {
        super("Cannot checkout an empty cart");
    }

}

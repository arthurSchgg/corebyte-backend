package com.br.corebyte.exception.userException;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String name) {
        super("There is already a user registered with that name: " + name);
    }
}

package com.br.corebyte.exception.userException;

import java.util.UUID;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(UUID id) {
        super("User not found with the id: " + id);
    }

    public UserNotFoundException(String name) {
        super("User not found with the name: " + name);
    }
}

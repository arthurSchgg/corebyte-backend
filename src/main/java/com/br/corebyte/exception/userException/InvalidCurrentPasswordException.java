package com.br.corebyte.exception.userException;

public class InvalidCurrentPasswordException extends RuntimeException {

    public InvalidCurrentPasswordException() {
        super("The current password is incorrect");
    }
}

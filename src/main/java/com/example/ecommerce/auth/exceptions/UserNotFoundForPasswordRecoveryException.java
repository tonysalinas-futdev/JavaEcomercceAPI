package com.example.ecommerce.auth.exceptions;

public class UserNotFoundForPasswordRecoveryException extends RuntimeException {
    public UserNotFoundForPasswordRecoveryException() {
        super("User not found for password recovery");
    }
}

package com.example.ecommerce.auth.exceptions;

public class UserNotFoundForAuthenticationException extends RuntimeException {
    public UserNotFoundForAuthenticationException() {
        super("User not found for authentication");
    }
}

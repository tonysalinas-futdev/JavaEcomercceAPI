package com.example.ecommerce.auth.exceptions.otp;

public class PasswordRecoveryException extends RuntimeException {
    public PasswordRecoveryException() {
        super("Unable to process password recovery request.");
    }
}

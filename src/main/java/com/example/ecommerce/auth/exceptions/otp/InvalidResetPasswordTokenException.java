package com.example.ecommerce.auth.exceptions.otp;

public class InvalidResetPasswordTokenException extends RuntimeException {
    public InvalidResetPasswordTokenException() {
        super("The reset password token is invalid");
    }
}

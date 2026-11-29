package com.example.ecommerce.auth.exceptions.otp;

public class ResetPasswordTokenNotFoundException extends RuntimeException {
    public ResetPasswordTokenNotFoundException() {
        super("The reset password token was not found");
    }
}

package com.example.ecommerce.auth.exceptions.otp;

public class ResetPasswordTokenAlreadyConsumedException extends RuntimeException {
    public ResetPasswordTokenAlreadyConsumedException() {
        super("The reset password token has already been used");
    }
}

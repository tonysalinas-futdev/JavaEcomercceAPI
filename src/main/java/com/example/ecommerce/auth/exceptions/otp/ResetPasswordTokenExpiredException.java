package com.example.ecommerce.auth.exceptions.otp;

public class ResetPasswordTokenExpiredException extends RuntimeException {
    public ResetPasswordTokenExpiredException() {
        super("The reset password token code has expired");
    }
}

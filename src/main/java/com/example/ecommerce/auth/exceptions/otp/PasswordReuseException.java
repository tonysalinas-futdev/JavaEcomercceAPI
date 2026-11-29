package com.example.ecommerce.auth.exceptions.otp;

public class PasswordReuseException extends RuntimeException{
    public PasswordReuseException(){super("The new password must be different from the current password");}
}

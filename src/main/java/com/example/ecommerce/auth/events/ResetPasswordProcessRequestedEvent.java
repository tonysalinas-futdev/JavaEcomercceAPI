package com.example.ecommerce.auth.events;

public record ResetPasswordProcessRequestedEvent(
        String email,
        String token
) {
}

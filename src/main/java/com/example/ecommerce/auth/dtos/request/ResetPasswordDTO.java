package com.example.ecommerce.auth.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;


public record ResetPasswordDTO(
       @NotBlank(
                message =
                        "The password must contain at least one uppercase letter, one lowercase letter, one number, and one special character among @$!%*?&#")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*#?&]{8,}$")
        String password
) {
}

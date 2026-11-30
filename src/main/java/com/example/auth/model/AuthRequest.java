package com.example.auth.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthRequest(

        @NotBlank(message = "Email is required")
        // Plain @Email accepts dotless domains like "user@localhost"; require a TLD.
        @Email(regexp = "^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$",
                message = "Email must be a valid email address")
        String email,

        // BCrypt only uses the first 72 bytes of input.
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String password
) {
    public AuthRequest {
        if (email != null) {
            email = email.trim().toLowerCase();
        }
    }
}

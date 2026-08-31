package com.enelrith.execonomy.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record CreateUserRequest(
        @Size(message = "{user.email.size}", max = 256)
        @Email(message = "{user.email.email}")
        @NotBlank(message = "{user.email.notBlank}")
        String email,
        @Size(message = "{user.password.size}", min = 12, max = 64)
        @NotBlank(message = "{user.password.notBlank}")
        String rawPassword,
        @Size(message = "{user.firstName.size}", max = 255)
        @NotBlank(message = "{user.firstName.notBlank}")
        String firstName,
        @Size(message = "{user.lastName.size}", max = 255)
        @NotBlank(message = "{user.lastName.notBlank}")
        String lastName) {
    public CreateUserRequest {
        email = email != null ? email.strip().toLowerCase(Locale.ROOT) : null;
        firstName = firstName != null ? firstName.strip() : null;
        lastName = lastName != null ? lastName.strip() : null;
    }
}

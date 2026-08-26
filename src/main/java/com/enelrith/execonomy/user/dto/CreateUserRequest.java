package com.enelrith.execonomy.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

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
}
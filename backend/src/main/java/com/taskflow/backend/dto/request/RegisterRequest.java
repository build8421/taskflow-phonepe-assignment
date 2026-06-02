package com.taskflow.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "is required")
        String name,

        @NotBlank(message = "is required")
        @Email(message = "is invalid")
        String email,

        @NotBlank(message = "is required")
        @Size(min = 8, message = "must be at least 8 characters")
        String password
) {}

package com.taskflow.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "is required")
        @Email(message = "is invalid")
        String email,

        @NotBlank(message = "is required")
        String password
) {}

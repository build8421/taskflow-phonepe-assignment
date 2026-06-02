package com.taskflow.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateProjectRequest(
        @NotBlank(message = "is required")
        String name,

        String description
) {}

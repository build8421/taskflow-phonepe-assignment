package com.taskflow.backend.dto.response;

public record AuthResponse(
        String token,
        UserResponse user
) {}

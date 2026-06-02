package com.taskflow.backend.dto.request;

public record UpdateProjectRequest(
        String name,
        String description
) {}

package com.taskflow.backend.dto.response;

import com.taskflow.backend.entity.Project;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectDetailResponse(
        UUID id,
        String name,
        String description,
        UUID ownerId,
        Instant createdAt,
        List<TaskResponse> tasks
) {
    public static ProjectDetailResponse from(Project p, List<TaskResponse> tasks) {
        return new ProjectDetailResponse(p.getId(), p.getName(), p.getDescription(),
                p.getOwner().getId(), p.getCreatedAt(), tasks);
    }
}

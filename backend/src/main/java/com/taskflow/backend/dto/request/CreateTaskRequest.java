package com.taskflow.backend.dto.request;

import com.taskflow.backend.entity.TaskPriority;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTaskRequest(
        @NotBlank(message = "is required")
        String title,

        String description,

        TaskPriority priority,

        UUID assigneeId,

        LocalDate dueDate
) {}

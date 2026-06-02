package com.taskflow.backend.dto.request;

import com.taskflow.backend.entity.TaskPriority;
import com.taskflow.backend.entity.TaskStatus;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateTaskRequest(
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        UUID assigneeId,
        Boolean clearAssignee,
        LocalDate dueDate
) {}

package com.taskflow.backend.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TaskStatus {
    TODO, IN_PROGRESS, DONE;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static TaskStatus fromJson(String value) {
        if (value == null) return null;
        return switch (value.toLowerCase()) {
            case "todo" -> TODO;
            case "in_progress" -> IN_PROGRESS;
            case "done" -> DONE;
            default -> throw new IllegalArgumentException("Unknown status: " + value);
        };
    }
}

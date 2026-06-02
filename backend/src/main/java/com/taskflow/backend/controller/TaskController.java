package com.taskflow.backend.controller;

import com.taskflow.backend.dto.request.CreateTaskRequest;
import com.taskflow.backend.dto.request.UpdateTaskRequest;
import com.taskflow.backend.dto.response.TaskResponse;
import com.taskflow.backend.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/projects/{projectId}/tasks")
    public Object listTasks(
            @PathVariable UUID projectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID assignee,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "0") int limit) {
        if (page > 0 && limit > 0) {
            return taskService.listTasksPaged(projectId, status, assignee, page, limit);
        }
        return Map.of("tasks", taskService.listTasks(projectId, status, assignee));
    }

    @PostMapping("/projects/{projectId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@PathVariable UUID projectId,
                                   @Valid @RequestBody CreateTaskRequest req) {
        return taskService.create(projectId, req);
    }

    @PatchMapping("/tasks/{id}")
    public TaskResponse updateTask(@PathVariable UUID id,
                                   @RequestBody UpdateTaskRequest req) {
        return taskService.update(id, req);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable UUID id) {
        taskService.delete(id);
    }
}

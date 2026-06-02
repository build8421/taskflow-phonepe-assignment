package com.taskflow.backend.controller;

import com.taskflow.backend.dto.request.CreateProjectRequest;
import com.taskflow.backend.dto.request.UpdateProjectRequest;
import com.taskflow.backend.dto.response.ProjectDetailResponse;
import com.taskflow.backend.dto.response.ProjectResponse;
import com.taskflow.backend.dto.response.ProjectStatsResponse;
import com.taskflow.backend.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public Object list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "0") int limit) {
        if (page > 0 && limit > 0) {
            return projectService.listAccessiblePaged(page, limit);
        }
        return Map.of("projects", projectService.listAccessible());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest req) {
        return projectService.create(req);
    }

    @GetMapping("/{id}")
    public ProjectDetailResponse getById(@PathVariable UUID id) {
        return projectService.getById(id);
    }

    @PatchMapping("/{id}")
    public ProjectResponse update(@PathVariable UUID id, @RequestBody UpdateProjectRequest req) {
        return projectService.update(id, req);
    }

    @GetMapping("/{id}/stats")
    public ProjectStatsResponse stats(@PathVariable UUID id) {
        return projectService.getStats(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        projectService.delete(id);
    }
}

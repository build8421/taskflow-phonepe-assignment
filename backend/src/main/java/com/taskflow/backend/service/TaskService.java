package com.taskflow.backend.service;

import com.taskflow.backend.dto.request.CreateTaskRequest;
import com.taskflow.backend.dto.request.UpdateTaskRequest;
import com.taskflow.backend.dto.response.PagedResponse;
import com.taskflow.backend.dto.response.TaskResponse;
import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.TaskStatus;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.exception.ForbiddenException;
import com.taskflow.backend.exception.NotFoundException;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public List<TaskResponse> listTasks(UUID projectId, String statusParam, UUID assigneeId) {
        findProject(projectId);
        TaskStatus status = StringUtils.hasText(statusParam) ? TaskStatus.fromJson(statusParam) : null;
        return taskRepository.findByProjectWithFilters(projectId, status, assigneeId)
                .stream().map(TaskResponse::from).toList();
    }

    public PagedResponse<TaskResponse> listTasksPaged(
            UUID projectId, String statusParam, UUID assigneeId, int page, int limit) {
        findProject(projectId);
        TaskStatus status = StringUtils.hasText(statusParam) ? TaskStatus.fromJson(statusParam) : null;
        var pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        return PagedResponse.of(
                taskRepository.findByProjectWithFilters(projectId, status, assigneeId, pageable)
                        .map(TaskResponse::from),
                limit
        );
    }

    public TaskResponse create(UUID projectId, CreateTaskRequest req) {
        Project project = findProject(projectId);
        User creator = currentUser();

        User assignee = null;
        if (req.assigneeId() != null) {
            assignee = userRepository.findById(req.assigneeId())
                    .orElseThrow(() -> new NotFoundException("Assignee not found"));
        }

        Task task = Task.builder()
                .title(req.title())
                .description(req.description())
                .priority(req.priority() != null ? req.priority() : com.taskflow.backend.entity.TaskPriority.MEDIUM)
                .project(project)
                .assignee(assignee)
                .creator(creator)
                .dueDate(req.dueDate())
                .build();

        return TaskResponse.from(taskRepository.save(task));
    }

    public TaskResponse update(UUID taskId, UpdateTaskRequest req) {
        Task task = findTask(taskId);
        User current = currentUser();

        // any project member (owner or assignee) can update
        boolean isOwner = task.getProject().getOwner().getId().equals(current.getId());
        boolean isAssignee = task.getAssignee() != null && task.getAssignee().getId().equals(current.getId());
        boolean isCreator = task.getCreator().getId().equals(current.getId());
        if (!isOwner && !isAssignee && !isCreator) {
            throw new ForbiddenException("Not authorized to update this task");
        }

        if (StringUtils.hasText(req.title())) task.setTitle(req.title());
        if (req.description() != null) task.setDescription(req.description());
        if (req.status() != null) task.setStatus(req.status());
        if (req.priority() != null) task.setPriority(req.priority());
        if (req.dueDate() != null) task.setDueDate(req.dueDate());

        if (Boolean.TRUE.equals(req.clearAssignee())) {
            task.setAssignee(null);
        } else if (req.assigneeId() != null) {
            User assignee = userRepository.findById(req.assigneeId())
                    .orElseThrow(() -> new NotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    public void delete(UUID taskId) {
        Task task = findTask(taskId);
        UUID currentId = currentPrincipal().getId();

        boolean isProjectOwner = task.getProject().getOwner().getId().equals(currentId);
        boolean isCreator = task.getCreator().getId().equals(currentId);

        if (!isProjectOwner && !isCreator) {
            throw new ForbiddenException("Only project owner or task creator can delete");
        }

        taskRepository.delete(task);
    }

    private Task findTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }

    private Project findProject(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    private User currentUser() {
        String email = currentPrincipal().getUsername();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private UserPrincipal currentPrincipal() {
        return (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}

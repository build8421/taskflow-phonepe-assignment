package com.taskflow.backend.service;

import com.taskflow.backend.dto.request.CreateProjectRequest;
import com.taskflow.backend.dto.request.UpdateProjectRequest;
import com.taskflow.backend.dto.response.PagedResponse;
import com.taskflow.backend.dto.response.ProjectDetailResponse;
import com.taskflow.backend.dto.response.ProjectResponse;
import com.taskflow.backend.dto.response.ProjectStatsResponse;
import com.taskflow.backend.dto.response.TaskResponse;
import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.exception.ForbiddenException;
import com.taskflow.backend.exception.NotFoundException;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public List<ProjectResponse> listAccessible() {
        User user = currentUser();
        return projectRepository.findAccessibleByUser(user)
                .stream().map(ProjectResponse::from).toList();
    }

    public PagedResponse<ProjectResponse> listAccessiblePaged(int page, int limit) {
        User user = currentUser();
        var pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        return PagedResponse.of(
                projectRepository.findAccessibleByUser(user, pageable)
                        .map(ProjectResponse::from),
                limit
        );
    }

    public ProjectResponse create(CreateProjectRequest req) {
        User user = currentUser();
        Project project = Project.builder()
                .name(req.name())
                .description(req.description())
                .owner(user)
                .build();
        return ProjectResponse.from(projectRepository.save(project));
    }

    public ProjectDetailResponse getById(UUID id) {
        Project project = findProject(id);
        List<TaskResponse> tasks = taskRepository.findByProjectId(id)
                .stream().map(TaskResponse::from).toList();
        return ProjectDetailResponse.from(project, tasks);
    }

    public ProjectResponse update(UUID id, UpdateProjectRequest req) {
        Project project = findProject(id);
        requireOwner(project);

        if (StringUtils.hasText(req.name())) project.setName(req.name());
        if (req.description() != null) project.setDescription(req.description());

        return ProjectResponse.from(projectRepository.save(project));
    }

    public ProjectStatsResponse getStats(UUID id) {
        findProject(id); // verify exists
        var tasks = taskRepository.findByProjectId(id);

        long total = tasks.size();

        Map<String, Long> byStatus = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getStatus().toJson(),
                        Collectors.counting()
                ));

        Map<String, Long> byPriority = tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getPriority().toJson(),
                        Collectors.counting()
                ));

        return new ProjectStatsResponse(total, byStatus, byPriority);
    }

    @Transactional
    public void delete(UUID id) {
        Project project = findProject(id);
        requireOwner(project);
        taskRepository.deleteAllByProjectId(id);
        projectRepository.delete(project);
    }

    private Project findProject(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    private void requireOwner(Project project) {
        UUID currentId = currentPrincipal().getId();
        if (!project.getOwner().getId().equals(currentId)) {
            throw new ForbiddenException("Only project owner can perform this action");
        }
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

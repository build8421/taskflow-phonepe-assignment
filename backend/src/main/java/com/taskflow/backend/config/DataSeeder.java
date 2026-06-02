package com.taskflow.backend.config;

import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.TaskPriority;
import com.taskflow.backend.entity.TaskStatus;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail("test@example.com")) {
            log.info("Seed data already present, skipping.");
            return;
        }

        log.info("Seeding test data...");

        User alice = userRepository.save(User.builder()
                .name("Alice Johnson")
                .email("test@example.com")
                .password(passwordEncoder.encode("password123"))
                .build());

        User bob = userRepository.save(User.builder()
                .name("Bob Smith")
                .email("bob@example.com")
                .password(passwordEncoder.encode("password123"))
                .build());

        User carol = userRepository.save(User.builder()
                .name("Carol White")
                .email("carol@example.com")
                .password(passwordEncoder.encode("password123"))
                .build());

        User dan = userRepository.save(User.builder()
                .name("Dan Brown")
                .email("dan@example.com")
                .password(passwordEncoder.encode("password123"))
                .build());

        User eve = userRepository.save(User.builder()
                .name("Eve Davis")
                .email("eve@example.com")
                .password(passwordEncoder.encode("password123"))
                .build());

        String[] extraProjects = {
            "Mobile App", "API Gateway", "Design System", "Data Pipeline",
            "Admin Dashboard", "Payment Integration", "Search Service",
            "Notification System", "Analytics Platform", "DevOps Tooling"
        };
        for (String name : extraProjects) {
            projectRepository.save(Project.builder()
                    .name(name)
                    .owner(alice)
                    .build());
        }

        Project project = projectRepository.save(Project.builder()
                .name("Website Redesign")
                .description("Click me — has tasks, kanban board, filters, and drag-and-drop")
                .owner(alice)
                .build());

        taskRepository.save(Task.builder()
                .title("Design new homepage")
                .description("Create Figma mockups for the new homepage layout")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.HIGH)
                .project(project)
                .creator(alice)
                .assignee(carol)
                .dueDate(LocalDate.now().plusDays(7))
                .build());

        taskRepository.save(Task.builder()
                .title("Implement authentication flow")
                .description("Build login and registration pages")
                .status(TaskStatus.IN_PROGRESS)
                .priority(TaskPriority.HIGH)
                .project(project)
                .creator(alice)
                .assignee(bob)
                .dueDate(LocalDate.now().plusDays(3))
                .build());

        taskRepository.save(Task.builder()
                .title("Write unit tests")
                .description("Cover service layer with unit tests")
                .status(TaskStatus.DONE)
                .priority(TaskPriority.MEDIUM)
                .project(project)
                .creator(bob)
                .assignee(dan)
                .build());

        taskRepository.save(Task.builder()
                .title("Set up CI/CD pipeline")
                .description("Configure GitHub Actions for build and deploy")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.MEDIUM)
                .project(project)
                .creator(alice)
                .assignee(eve)
                .dueDate(LocalDate.now().plusDays(10))
                .build());

        taskRepository.save(Task.builder()
                .title("Accessibility audit")
                .description("Run axe audit and fix WCAG AA violations")
                .status(TaskStatus.IN_PROGRESS)
                .priority(TaskPriority.LOW)
                .project(project)
                .creator(carol)
                .assignee(carol)
                .dueDate(LocalDate.now().plusDays(5))
                .build());

        taskRepository.save(Task.builder()
                .title("Update API documentation")
                .description("Document all endpoints in the README and Postman collection")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.LOW)
                .project(project)
                .creator(alice)
                .build());

        log.info("Seed data created. Login: test@example.com / password123");
    }
}

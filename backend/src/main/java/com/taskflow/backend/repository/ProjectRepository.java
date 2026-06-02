package com.taskflow.backend.repository;

import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN Task t ON t.project = p
            WHERE p.owner = :user OR t.assignee = :user OR t.creator = :user
            """)
    List<Project> findAccessibleByUser(@Param("user") User user);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN Task t ON t.project = p
            WHERE p.owner = :user OR t.assignee = :user OR t.creator = :user
            """)
    Page<Project> findAccessibleByUser(@Param("user") User user, Pageable pageable);
}

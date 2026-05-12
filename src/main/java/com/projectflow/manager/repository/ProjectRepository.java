package com.projectflow.manager.repository;

import com.projectflow.manager.entity.Project;
import com.projectflow.manager.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    long countByStatus(ProjectStatus status);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.status = 'IN_PROGRESS' OR p.status = 'COMPLETION_REQUESTED' OR p.status IS NULL")
    long countAllActiveProjects();
}

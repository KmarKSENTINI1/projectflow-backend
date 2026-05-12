package com.projectflow.manager.service;

import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.project.ProjectRequest;
import com.projectflow.manager.dto.project.ProjectResponse;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
    ProjectResponse createProject(ProjectRequest request);
    ProjectResponse updateProject(Long id, ProjectRequest request);
    void deleteProject(Long id);
    ProjectResponse getProjectById(Long id);
    PagedResponse<ProjectResponse> getAllProjects(Pageable pageable);
    PagedResponse<ProjectResponse> getProjectsForEmployee(String employeeEmail, Pageable pageable);
    PagedResponse<EmployeeResponse> getEmployeesByProjectId(Long projectId, Pageable pageable);

    ProjectResponse requestCompletion(Long id);
    ProjectResponse approveCompletion(Long id);
    ProjectResponse rejectCompletion(Long id);
}

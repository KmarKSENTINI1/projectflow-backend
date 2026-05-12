package com.projectflow.manager.controller;

import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.project.ProjectRequest;
import com.projectflow.manager.dto.project.ProjectResponse;
import com.projectflow.manager.security.SecurityUtils;
import com.projectflow.manager.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponse<ProjectResponse>> getAllProjects(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(projectService.getAllProjects(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @GetMapping("/my-projects")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<PagedResponse<ProjectResponse>> getMyProjects(@PageableDefault(size = 10) Pageable pageable) {
        String employeeEmail = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(projectService.getProjectsForEmployee(employeeEmail, pageable));
    }

    @GetMapping("/{id}/employees")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<PagedResponse<EmployeeResponse>> getEmployeesByProject(@PathVariable Long id,
                                                                                 @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(projectService.getEmployeesByProjectId(id, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    @PostMapping("/{id}/request-completion")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ProjectResponse> requestCompletion(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.requestCompletion(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> approveCompletion(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.approveCompletion(id));
    }

    @PostMapping("/{id}/reject-completion")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> rejectCompletion(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.rejectCompletion(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}

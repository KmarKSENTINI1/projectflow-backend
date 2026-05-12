package com.projectflow.manager.service.impl;

import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.project.ProjectRequest;
import com.projectflow.manager.dto.project.ProjectResponse;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;
import com.projectflow.manager.entity.ProjectStatus;
import com.projectflow.manager.entity.Role;
import com.projectflow.manager.exception.ResourceNotFoundException;
import com.projectflow.manager.mapper.EntityMapper;
import com.projectflow.manager.repository.AffectationRepository;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.repository.ProjectRepository;
import com.projectflow.manager.service.ProjectService;
import com.projectflow.manager.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;
    private final AffectationRepository affectationRepository;
    private final NotificationService notificationService;

    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Project saved = projectRepository.save(project);
        log.info("Project created with id: {}", saved.getId());
        return EntityMapper.toProjectResponse(saved);
    }

    @Override
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project existing = getProjectOrThrow(id);
        existing.setName(request.getName());
        existing.setDescription(request.getDescription());

        Project updated = projectRepository.save(existing);
        log.info("Project updated with id: {}", updated.getId());
        return EntityMapper.toProjectResponse(updated);
    }

    @Override
    public void deleteProject(Long id) {
        Project project = getProjectOrThrow(id);
        projectRepository.delete(project);
        log.info("Project deleted with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        return EntityMapper.toProjectResponse(getProjectOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponse> getAllProjects(Pageable pageable) {
        Page<ProjectResponse> page = projectRepository.findAll(pageable).map(EntityMapper::toProjectResponse);
        return PagedResponse.fromPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponse> getProjectsForEmployee(String employeeEmail, Pageable pageable) {
        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + employeeEmail));

        Page<ProjectResponse> page = affectationRepository.findProjectsByEmployeeId(employee.getId(), pageable)
                .map(EntityMapper::toProjectResponse);

        return PagedResponse.fromPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeResponse> getEmployeesByProjectId(Long projectId, Pageable pageable) {
        getProjectOrThrow(projectId);

        Page<EmployeeResponse> page = affectationRepository.findEmployeesByProjectId(projectId, pageable)
                .map(EntityMapper::toEmployeeResponse);

        return PagedResponse.fromPage(page);
    }

    @Override
    public ProjectResponse requestCompletion(Long id) {
        Project project = getProjectOrThrow(id);
        project.setStatus(ProjectStatus.COMPLETION_REQUESTED);
        Project saved = projectRepository.save(project);
        
        notifyAdmins(String.format("Completion REQUESTED for project '%s' by %s", 
            project.getName(), com.projectflow.manager.security.SecurityUtils.getCurrentUserEmail()));
            
        return EntityMapper.toProjectResponse(saved);
    }

    @Override
    public ProjectResponse approveCompletion(Long id) {
        Project project = getProjectOrThrow(id);
        project.setStatus(ProjectStatus.COMPLETED);
        Project saved = projectRepository.save(project);
        
        notifyEmployeesOnProject(project, String.format("Admin has APPROVED completion for project '%s'. Well done!", project.getName()));
            
        return EntityMapper.toProjectResponse(saved);
    }

    @Override
    public ProjectResponse rejectCompletion(Long id) {
        Project project = getProjectOrThrow(id);
        project.setStatus(ProjectStatus.IN_PROGRESS);
        Project saved = projectRepository.save(project);
        
        notifyEmployeesOnProject(project, String.format("Admin has REJECTED completion for project '%s'. Please review your work.", project.getName()));
            
        return EntityMapper.toProjectResponse(saved);
    }

    private void notifyAdmins(String message) {
        employeeRepository.findAll().stream()
                .filter(e -> e.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.sendNotification(admin.getEmail(), message));
    }

    private void notifyEmployeesOnProject(Project project, String message) {
        affectationRepository.findByProjectId(project.getId()).stream()
                .map(com.projectflow.manager.entity.Affectation::getEmployee)
                .forEach(emp -> notificationService.sendNotification(emp.getEmail(), message));
    }

    private Project getProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }
}

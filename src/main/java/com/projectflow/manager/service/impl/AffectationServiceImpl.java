package com.projectflow.manager.service.impl;

import com.projectflow.manager.dto.affectation.AffectationRequest;
import com.projectflow.manager.dto.affectation.AffectationResponse;
import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.entity.Affectation;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;
import com.projectflow.manager.entity.AssignmentStatus;
import com.projectflow.manager.entity.ProjectStatus;
import com.projectflow.manager.exception.BadRequestException;
import com.projectflow.manager.exception.ConflictException;
import com.projectflow.manager.entity.Role;
import com.projectflow.manager.exception.ResourceNotFoundException;
import com.projectflow.manager.mapper.EntityMapper;
import com.projectflow.manager.repository.AffectationRepository;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.repository.ProjectRepository;
import com.projectflow.manager.service.AffectationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projectflow.manager.service.NotificationService;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AffectationServiceImpl implements AffectationService {

    private final AffectationRepository affectationRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;

    @Override
    public AffectationResponse createAffectation(AffectationRequest request) {
        validateDates(request.getStartDate(), request.getEndDate());

        Employee employee = getEmployeeOrThrow(request.getEmployeeId());
        Project project = getProjectOrThrow(request.getProjectId());

        if (affectationRepository.existsByEmployeeIdAndProjectIdAndStartDate(
                employee.getId(), project.getId(), request.getStartDate())) {
            throw new ConflictException("Affectation already exists for the same employee, project and start date");
        }

        Affectation affectation = Affectation.builder()
                .employee(employee)
                .project(project)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(AssignmentStatus.PENDING)
                .build();

        Affectation saved = affectationRepository.save(affectation);
        log.info("Affectation created with id: {}", saved.getId());
        
        // Set project status to ASSIGNED_PENDING
        project.setStatus(ProjectStatus.ASSIGNED_PENDING);
        projectRepository.save(project);
        
        // Send notification to the employee
        String message = String.format("You have been assigned to project '%s' from %s to %s. Please accept or reject the assignment.", 
            project.getName(), request.getStartDate(), request.getEndDate());
        notificationService.sendNotification(employee.getEmail(), message);
        
        return EntityMapper.toAffectationResponse(saved);
    }

    @Override
    public AffectationResponse updateAffectation(Long id, AffectationRequest request) {
        validateDates(request.getStartDate(), request.getEndDate());

        Affectation existing = getAffectationOrThrow(id);
        Employee employee = getEmployeeOrThrow(request.getEmployeeId());
        Project project = getProjectOrThrow(request.getProjectId());

        boolean duplicateExists = affectationRepository.existsByEmployeeIdAndProjectIdAndStartDateAndIdNot(
                employee.getId(),
                project.getId(),
                request.getStartDate(),
                id
        );

        if (duplicateExists) {
            throw new ConflictException("Affectation already exists for the same employee, project and start date");
        }

        existing.setEmployee(employee);
        existing.setProject(project);
        existing.setStartDate(request.getStartDate());
        existing.setEndDate(request.getEndDate());

        Affectation updated = affectationRepository.save(existing);
        log.info("Affectation updated with id: {}", updated.getId());
        return EntityMapper.toAffectationResponse(updated);
    }

    @Override
    public void deleteAffectation(Long id) {
        Affectation affectation = getAffectationOrThrow(id);
        affectationRepository.delete(affectation);
        log.info("Affectation deleted with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public AffectationResponse getAffectationById(Long id) {
        return EntityMapper.toAffectationResponse(getAffectationOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AffectationResponse> getAllAffectations(Pageable pageable) {
        Page<AffectationResponse> page = affectationRepository.findAll(pageable)
                .map(EntityMapper::toAffectationResponse);
        return PagedResponse.fromPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AffectationResponse> getAffectationsByEmployeeId(Long employeeId, Pageable pageable) {
        getEmployeeOrThrow(employeeId);
        Page<AffectationResponse> page = affectationRepository.findByEmployeeId(employeeId, pageable)
                .map(EntityMapper::toAffectationResponse);
        return PagedResponse.fromPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AffectationResponse> getAffectationsByProjectId(Long projectId, Pageable pageable) {
        getProjectOrThrow(projectId);
        Page<AffectationResponse> page = affectationRepository.findByProjectId(projectId, pageable)
                .map(EntityMapper::toAffectationResponse);
        return PagedResponse.fromPage(page);
    }

    @Override
    public AffectationResponse acceptAssignment(Long id) {
        Affectation affectation = getAffectationOrThrow(id);
        affectation.setStatus(AssignmentStatus.ACCEPTED);
        Affectation saved = affectationRepository.save(affectation);
        
        Project project = affectation.getProject();
        project.setStatus(ProjectStatus.IN_PROGRESS);
        projectRepository.save(project);
        
        // Notify Admins
        notifyAdmins(String.format("Employee %s has ACCEPTED the assignment for project '%s'", 
            affectation.getEmployee().getName(), project.getName()));
            
        return EntityMapper.toAffectationResponse(saved);
    }

    @Override
    public AffectationResponse rejectAssignment(Long id) {
        Affectation affectation = getAffectationOrThrow(id);
        affectation.setStatus(AssignmentStatus.REJECTED);
        Affectation saved = affectationRepository.save(affectation);
        
        // Reset project status if no other active assignments? For now just keep it as is or reset to something.
        // Actually, if rejected, it stays ASSIGNED_PENDING if other assignments exist?
        // Let's just keep it simple for now.
        
        // Notify Admins
        notifyAdmins(String.format("Employee %s has REJECTED the assignment for project '%s'", 
            affectation.getEmployee().getName(), affectation.getProject().getName()));
            
        return EntityMapper.toAffectationResponse(saved);
    }

    private void notifyAdmins(String message) {
        employeeRepository.findAll().stream()
                .filter(e -> e.getRole() == Role.ADMIN)
                .forEach(admin -> notificationService.sendNotification(admin.getEmail(), message));
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BadRequestException("End date must be equal to or after start date");
        }
    }

    private Affectation getAffectationOrThrow(Long id) {
        return affectationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Affectation not found with id: " + id));
    }

    private Employee getEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private Project getProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }
}

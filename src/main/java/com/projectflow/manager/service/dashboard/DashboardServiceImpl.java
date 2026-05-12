package com.projectflow.manager.service.dashboard;

import com.projectflow.manager.dto.dashboard.AdminDashboardDTO;
import com.projectflow.manager.dto.dashboard.EmployeeDashboardDTO;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;
import com.projectflow.manager.entity.ProjectStatus;
import com.projectflow.manager.mapper.EntityMapper;
import com.projectflow.manager.repository.AffectationRepository;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final AffectationRepository affectationRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardDTO getAdminDashboard() {
        log.debug("[AdminDashboard] Computing dashboard metrics...");
        
        long totalEmployees = employeeRepository.count();
        long totalProjects = projectRepository.count();
        
        // Use optimized repository methods instead of loading all projects
        long activeProjects = projectRepository.countAllActiveProjects();
        long completedProjects = projectRepository.countByStatus(ProjectStatus.COMPLETED);
        
        log.debug("[AdminDashboard] totalEmployees={}, totalProjects={}, activeProjects={}, completedProjects={}", 
                     totalEmployees, totalProjects, activeProjects, completedProjects);
        
        // Count unassigned employees
        long unassignedEmployees = 0;
        try {
            List<Employee> allEmployees = employeeRepository.findAll();
            Set<Long> assignedEmployeeIds = new HashSet<>();
            
            // We only care about employees in the affectations table
            affectationRepository.findAll().forEach(aff -> {
                if (aff.getEmployee() != null) {
                    assignedEmployeeIds.add(aff.getEmployee().getId());
                }
            });
            
            unassignedEmployees = allEmployees.stream()
                    .filter(emp -> !assignedEmployeeIds.contains(emp.getId()))
                    .count();
                    
            log.debug("[AdminDashboard] unassignedEmployees={}", unassignedEmployees);
        } catch (Exception e) {
            log.warn("[AdminDashboard] Error computing unassigned employees", e);
        }

        long totalAffectations = affectationRepository.count();

        return new AdminDashboardDTO(
                totalEmployees,
                totalProjects,
                activeProjects,
                completedProjects,
                unassignedEmployees,
                totalAffectations
        );
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDashboardDTO getEmployeeDashboard(String email) {
        log.debug("[EmployeeDashboard] Getting dashboard for email={}", email);
        
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + email));

        // Use optimized query that respects both dates and project status
        List<Project> activeProjects = affectationRepository.findActiveProjectsByEmployeeId(employee.getId());
        
        log.debug("[EmployeeDashboard] activeProjects count={}", activeProjects.size());

        return new EmployeeDashboardDTO(
                EntityMapper.toEmployeeResponse(employee),
                activeProjects.size(),
                activeProjects.stream()
                        .map(EntityMapper::toProjectResponse)
                        .toList()
        );
    }
}

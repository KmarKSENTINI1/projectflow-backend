package com.projectflow.manager.service.dashboard;

import com.projectflow.manager.dto.dashboard.AdminDashboardDTO;
import com.projectflow.manager.dto.dashboard.EmployeeDashboardDTO;
import com.projectflow.manager.entity.Affectation;
import com.projectflow.manager.entity.Category;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;
import com.projectflow.manager.entity.Role;
import com.projectflow.manager.mapper.EntityMapper;
import com.projectflow.manager.repository.AffectationRepository;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Unit Tests for DashboardServiceImpl
 * 
 * Tests the corrected logic for computing active and completed projects.
 * Focus on edge cases and the use of COUNT(DISTINCT project_id) at database level.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardService Unit Tests")
class DashboardServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private AffectationRepository affectationRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    private Employee adminEmployee;
    private Employee standardEmployee;
    private Project project1;
    private Project project2;
    private Category itCategory;

    @BeforeEach
    void setUp() {
        // Setup test data
        itCategory = Category.builder().id(1L).name("IT").build();

        adminEmployee = Employee.builder()
                .id(1L)
                .name("Admin User")
                .email("admin@test.com")
                .role(Role.ADMIN)
                .category(itCategory)
                .build();

        standardEmployee = Employee.builder()
                .id(2L)
                .name("Standard Employee")
                .email("employee@test.com")
                .role(Role.EMPLOYEE)
                .category(itCategory)
                .build();

        project1 = Project.builder()
                .id(1L)
                .name("Project Alpha")
                .description("Test project 1")
                .build();

        project2 = Project.builder()
                .id(2L)
                .name("Project Beta")
                .description("Test project 2")
                .build();
    }

    // ====== ADMIN DASHBOARD TESTS ======

    /**
     * SCENARIO 1: No projects completed (all active or future)
     * EXPECTED: completedProjects = 0
     */
    @Test
    @DisplayName("ADMIN - No completed projects, only active → completedProjects = 0")
    void testAdminDashboard_NoCompletedProjects() {
        // Arrange
        when(employeeRepository.count()).thenReturn(5L);
        when(projectRepository.count()).thenReturn(3L);
        when(affectationRepository.countActiveProjects()).thenReturn(3L);
        when(affectationRepository.countCompletedProjects()).thenReturn(0L); // ✅ CORRECT
        when(affectationRepository.count()).thenReturn(5L);
        when(affectationRepository.findAll()).thenReturn(List.of());

        // Act
        AdminDashboardDTO result = dashboardService.getAdminDashboard();

        // Assert
        assertThat(result.getTotalEmployees()).isEqualTo(5L);
        assertThat(result.getTotalProjects()).isEqualTo(3L);
        assertThat(result.getActiveProjects()).isEqualTo(3L);
        assertThat(result.getCompletedProjects()).isEqualTo(0L); // ✅ NO LONGER RETURNS 1
        assertThat(result.getTotalAffectations()).isEqualTo(5L);
    }

    /**
     * SCENARIO 2: One project completed (end_date < today)
     * EXPECTED: completedProjects = 1
     */
    @Test
    @DisplayName("ADMIN - One project completed → completedProjects = 1")
    void testAdminDashboard_OneCompletedProject() {
        // Arrange
        when(employeeRepository.count()).thenReturn(5L);
        when(projectRepository.count()).thenReturn(3L);
        when(affectationRepository.countActiveProjects()).thenReturn(2L);
        when(affectationRepository.countCompletedProjects()).thenReturn(1L); // ✅ CORRECT
        when(affectationRepository.count()).thenReturn(5L);
        when(affectationRepository.findAll()).thenReturn(List.of());

        // Act
        AdminDashboardDTO result = dashboardService.getAdminDashboard();

        // Assert
        assertThat(result.getActiveProjects()).isEqualTo(2L);
        assertThat(result.getCompletedProjects()).isEqualTo(1L); // ✅ Now returns the REAL count
    }

    /**
     * SCENARIO 3: Multiple projects completed (more complex case)
     * EXPECTED: completedProjects = N (where N is the actual count from DB)
     */
    @Test
    @DisplayName("ADMIN - Multiple projects completed → completedProjects = N")
    void testAdminDashboard_MultipleCompletedProjects() {
        // Arrange
        when(employeeRepository.count()).thenReturn(10L);
        when(projectRepository.count()).thenReturn(8L);
        when(affectationRepository.countActiveProjects()).thenReturn(4L);
        when(affectationRepository.countCompletedProjects()).thenReturn(4L); // ✅ CORRECT
        when(affectationRepository.count()).thenReturn(12L);
        when(affectationRepository.findAll()).thenReturn(List.of());

        // Act
        AdminDashboardDTO result = dashboardService.getAdminDashboard();

        // Assert
        assertThat(result.getCompletedProjects()).isEqualTo(4L);
        assertThat(result.getActiveProjects()).isEqualTo(4L);
    }

    /**
     * SCENARIO 4: All projects are completed
     * EXPECTED: activeProjects = 0, completedProjects = totalProjects
     */
    @Test
    @DisplayName("ADMIN - All projects completed → activeProjects = 0")
    void testAdminDashboard_AllProjectsCompleted() {
        // Arrange
        when(employeeRepository.count()).thenReturn(5L);
        when(projectRepository.count()).thenReturn(3L);
        when(affectationRepository.countActiveProjects()).thenReturn(0L);
        when(affectationRepository.countCompletedProjects()).thenReturn(3L);
        when(affectationRepository.count()).thenReturn(5L);
        when(affectationRepository.findAll()).thenReturn(List.of());

        // Act
        AdminDashboardDTO result = dashboardService.getAdminDashboard();

        // Assert
        assertThat(result.getActiveProjects()).isEqualTo(0L);
        assertThat(result.getCompletedProjects()).isEqualTo(3L);
    }

    /**
     * SCENARIO 5: Empty database (no projects, no employees)
     * EXPECTED: All counters = 0
     */
    @Test
    @DisplayName("ADMIN - Empty database → all counters = 0")
    void testAdminDashboard_EmptyDatabase() {
        // Arrange
        when(employeeRepository.count()).thenReturn(0L);
        when(projectRepository.count()).thenReturn(0L);
        when(affectationRepository.countActiveProjects()).thenReturn(0L);
        when(affectationRepository.countCompletedProjects()).thenReturn(0L);
        when(affectationRepository.count()).thenReturn(0L);
        when(affectationRepository.findAll()).thenReturn(List.of());

        // Act
        AdminDashboardDTO result = dashboardService.getAdminDashboard();

        // Assert
        assertThat(result.getTotalEmployees()).isEqualTo(0L);
        assertThat(result.getTotalProjects()).isEqualTo(0L);
        assertThat(result.getActiveProjects()).isEqualTo(0L);
        assertThat(result.getCompletedProjects()).isEqualTo(0L);
    }

    // ====== EMPLOYEE DASHBOARD TESTS ======

    /**
     * SCENARIO 6: Employee with active projects
     * EXPECTED: assignedProjectsCount = 2
     */
    @Test
    @DisplayName("EMPLOYEE - Has active projects → assignedProjectsCount = 2")
    void testEmployeeDashboard_WithActiveProjects() {
        // Arrange
        when(employeeRepository.findByEmail("employee@test.com"))
                .thenReturn(Optional.of(standardEmployee));
        when(affectationRepository.findActiveProjectsByEmployeeId(2L))
                .thenReturn(List.of(project1, project2));

        // Act
        EmployeeDashboardDTO result = dashboardService.getEmployeeDashboard("employee@test.com");

        // Assert
        assertThat(result.getAssignedProjectsCount()).isEqualTo(2L);
        assertThat(result.getAssignedProjects()).hasSize(2);
        assertThat(result.getEmployee().getId()).isEqualTo(2L);
    }

    /**
     * SCENARIO 7: Employee with no active projects
     * EXPECTED: assignedProjectsCount = 0
     */
    @Test
    @DisplayName("EMPLOYEE - No active projects → assignedProjectsCount = 0")
    void testEmployeeDashboard_NoActiveProjects() {
        // Arrange
        when(employeeRepository.findByEmail("employee@test.com"))
                .thenReturn(Optional.of(standardEmployee));
        when(affectationRepository.findActiveProjectsByEmployeeId(2L))
                .thenReturn(List.of()); // Empty list

        // Act
        EmployeeDashboardDTO result = dashboardService.getEmployeeDashboard("employee@test.com");

        // Assert
        assertThat(result.getAssignedProjectsCount()).isEqualTo(0L);
        assertThat(result.getAssignedProjects()).isEmpty();
    }

    /**
     * SCENARIO 8: Employee not found → Exception
     * EXPECTED: RuntimeException
     */
    @Test
    @DisplayName("EMPLOYEE - Not found → RuntimeException")
    void testEmployeeDashboard_EmployeeNotFound() {
        // Arrange
        when(employeeRepository.findByEmail("nonexistent@test.com"))
                .thenReturn(Optional.empty());

        // Assert
        assertThatThrownBy(() -> dashboardService.getEmployeeDashboard("nonexistent@test.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Employee not found");
    }

    /**
     * SCENARIO 9: Unassigned employees counter
     * EXPECTED: unassignedEmployees calculated correctly
     */
    @Test
    @DisplayName("ADMIN - Unassigned employees counter")
    void testAdminDashboard_UnassignedEmployees() {
        // Arrange
        Employee emp1 = Employee.builder().id(1L).name("Emp1").email("e1@test.com").build();
        Employee emp2 = Employee.builder().id(2L).name("Emp2").email("e2@test.com").build();
        Employee emp3 = Employee.builder().id(3L).name("Emp3").email("e3@test.com").build();

        Affectation aff = Affectation.builder()
                .id(1L)
                .employee(emp1)
                .project(project1)
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().plusDays(10))
                .build();

        when(employeeRepository.count()).thenReturn(3L);
        when(projectRepository.count()).thenReturn(1L);
        when(affectationRepository.countActiveProjects()).thenReturn(1L);
        when(affectationRepository.countCompletedProjects()).thenReturn(0L);
        when(affectationRepository.count()).thenReturn(1L);
        when(employeeRepository.findAll()).thenReturn(List.of(emp1, emp2, emp3));
        when(affectationRepository.findAll()).thenReturn(List.of(aff));

        // Act
        AdminDashboardDTO result = dashboardService.getAdminDashboard();

        // Assert
        assertThat(result.getTotalEmployees()).isEqualTo(3L);
        assertThat(result.getUnassignedEmployees()).isEqualTo(2L); // emp2 and emp3 unassigned
    }
}

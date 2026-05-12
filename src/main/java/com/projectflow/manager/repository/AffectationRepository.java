package com.projectflow.manager.repository;

import com.projectflow.manager.entity.Affectation;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AffectationRepository extends JpaRepository<Affectation, Long> {

    Page<Affectation> findByEmployeeId(Long employeeId, Pageable pageable);

    Page<Affectation> findByProjectId(Long projectId, Pageable pageable);

    List<Affectation> findByProjectId(Long projectId);

    boolean existsByEmployeeIdAndProjectIdAndStartDate(Long employeeId, Long projectId, LocalDate startDate);

    boolean existsByEmployeeIdAndProjectIdAndStartDateAndIdNot(
        Long employeeId,
        Long projectId,
        LocalDate startDate,
        Long id
    );

    @Query("select distinct p from Project p join Affectation a on a.project.id = p.id where a.employee.id = :employeeId")
    Page<Project> findProjectsByEmployeeId(Long employeeId, Pageable pageable);

    @Query("select distinct e from Employee e join Affectation a on a.employee.id = e.id where a.project.id = :projectId")
    Page<Employee> findEmployeesByProjectId(Long projectId, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT a.project.id) FROM Affectation a " +
           "WHERE a.project.status <> 'COMPLETED' " +
           "AND a.startDate <= CURRENT_DATE AND a.endDate >= CURRENT_DATE")
    long countActiveProjects();

    @Query("SELECT COUNT(DISTINCT a.project.id) FROM Affectation a " +
           "WHERE a.project.status = 'COMPLETED'")
    long countCompletedProjects();

    @Query("SELECT COUNT(DISTINCT a.project.id) FROM Affectation a " +
           "WHERE a.employee.id = :employeeId " +
           "AND a.project.status <> 'COMPLETED' " +
           "AND a.startDate <= CURRENT_DATE AND a.endDate >= CURRENT_DATE")
    long countActiveProjectsForEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT DISTINCT a.project FROM Affectation a " +
           "WHERE a.employee.id = :employeeId " +
           "AND a.project.status <> 'COMPLETED' " +
           "AND a.startDate <= CURRENT_DATE AND a.endDate >= CURRENT_DATE")
    List<Project> findActiveProjectsByEmployeeId(@Param("employeeId") Long employeeId);
}

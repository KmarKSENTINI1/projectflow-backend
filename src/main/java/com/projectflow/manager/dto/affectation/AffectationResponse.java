package com.projectflow.manager.dto.affectation;

import com.projectflow.manager.dto.common.EmployeeSummaryDto;
import com.projectflow.manager.dto.common.ProjectSummaryDto;

import com.projectflow.manager.entity.AssignmentStatus;

import java.time.LocalDate;

public class AffectationResponse {
    private Long id;
    private EmployeeSummaryDto employee;
    private ProjectSummaryDto project;
    private LocalDate startDate;
    private LocalDate endDate;
    private AssignmentStatus status;

    public AffectationResponse() {
    }

    public AffectationResponse(Long id, EmployeeSummaryDto employee, ProjectSummaryDto project, LocalDate startDate, LocalDate endDate, AssignmentStatus status) {
        this.id = id;
        this.employee = employee;
        this.project = project;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EmployeeSummaryDto getEmployee() {
        return employee;
    }

    public void setEmployee(EmployeeSummaryDto employee) {
        this.employee = employee;
    }

    public ProjectSummaryDto getProject() {
        return project;
    }

    public void setProject(ProjectSummaryDto project) {
        this.project = project;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }
}

package com.projectflow.manager.dto.dashboard;

import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.project.ProjectResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDashboardDTO {
    private EmployeeResponse employee;
    private long assignedProjectsCount;
    private List<ProjectResponse> assignedProjects;
}

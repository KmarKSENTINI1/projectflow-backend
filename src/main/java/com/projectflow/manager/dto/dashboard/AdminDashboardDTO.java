package com.projectflow.manager.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDTO {
    private long totalEmployees;
    private long totalProjects;
    private long activeProjects;
    private long completedProjects;
    private long unassignedEmployees;
    private long totalAffectations;
}

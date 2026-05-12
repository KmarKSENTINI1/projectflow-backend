package com.projectflow.manager.service.dashboard;

import com.projectflow.manager.dto.dashboard.AdminDashboardDTO;
import com.projectflow.manager.dto.dashboard.EmployeeDashboardDTO;

public interface DashboardService {
    AdminDashboardDTO getAdminDashboard();
    EmployeeDashboardDTO getEmployeeDashboard(String email);
}

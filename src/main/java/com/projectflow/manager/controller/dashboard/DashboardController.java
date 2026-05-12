package com.projectflow.manager.controller.dashboard;

import com.projectflow.manager.dto.dashboard.AdminDashboardDTO;
import com.projectflow.manager.dto.dashboard.EmployeeDashboardDTO;
import com.projectflow.manager.service.dashboard.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminDashboardDTO> getAdminDashboard() {
        AdminDashboardDTO dashboard = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/employee")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<EmployeeDashboardDTO> getEmployeeDashboard(Authentication authentication) {
        String email = authentication.getName();
        EmployeeDashboardDTO dashboard = dashboardService.getEmployeeDashboard(email);
        return ResponseEntity.ok(dashboard);
    }
}

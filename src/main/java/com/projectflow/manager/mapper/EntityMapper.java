package com.projectflow.manager.mapper;

import com.projectflow.manager.dto.affectation.AffectationResponse;
import com.projectflow.manager.dto.category.CategoryResponse;
import com.projectflow.manager.dto.common.CategorySummaryDto;
import com.projectflow.manager.dto.common.EmployeeSummaryDto;
import com.projectflow.manager.dto.common.ProjectSummaryDto;
import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.project.ProjectResponse;
import com.projectflow.manager.entity.Affectation;
import com.projectflow.manager.entity.Category;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.entity.Project;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static CategorySummaryDto toCategorySummaryDto(Category category) {
        return new CategorySummaryDto(category.getId(), category.getName());
    }

    public static CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }

    public static EmployeeSummaryDto toEmployeeSummaryDto(Employee employee) {
        return new EmployeeSummaryDto(employee.getId(), employee.getName(), employee.getEmail(), employee.getRole());
    }

    public static EmployeeResponse toEmployeeResponse(Employee employee) {
        return new EmployeeResponse(
            employee.getId(),
            employee.getName(),
            employee.getEmail(),
            employee.getRole(),
            toCategorySummaryDto(employee.getCategory())
        );
    }

    public static ProjectSummaryDto toProjectSummaryDto(Project project) {
        return new ProjectSummaryDto(project.getId(), project.getName(), project.getDescription(), project.getStatus());
    }

    public static ProjectResponse toProjectResponse(Project project) {
        return new ProjectResponse(project.getId(), project.getName(), project.getDescription(), project.getStatus());
    }

    public static AffectationResponse toAffectationResponse(Affectation affectation) {
        return new AffectationResponse(
            affectation.getId(),
            toEmployeeSummaryDto(affectation.getEmployee()),
            toProjectSummaryDto(affectation.getProject()),
            affectation.getStartDate(),
            affectation.getEndDate(),
            affectation.getStatus()
        );
    }
}

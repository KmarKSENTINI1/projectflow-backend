package com.projectflow.manager.dto.employee;

import com.projectflow.manager.dto.common.CategorySummaryDto;
import com.projectflow.manager.entity.Role;
public class EmployeeResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private CategorySummaryDto category;

    public EmployeeResponse() {
    }

    public EmployeeResponse(Long id, String name, String email, Role role, CategorySummaryDto category) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public CategorySummaryDto getCategory() {
        return category;
    }

    public void setCategory(CategorySummaryDto category) {
        this.category = category;
    }
}

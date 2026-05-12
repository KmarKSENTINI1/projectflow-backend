package com.projectflow.manager.dto.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EmployeeUpdateRequest {

    @NotBlank(message = "Employee name is required")
    @Size(max = 120, message = "Employee name must be at most 120 characters")
    private String name;

    @NotBlank(message = "Employee email is required")
    @Email(message = "Email format is invalid")
    @Size(max = 160, message = "Employee email must be at most 160 characters")
    private String email;

    @Size(min = 6, max = 255, message = "Password must be between 6 and 255 characters")
    private String password;

    @NotNull(message = "Category id is required")
    private Long categoryId;
}

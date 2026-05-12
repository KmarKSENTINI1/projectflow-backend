package com.projectflow.manager.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProjectRequest {

    @NotBlank(message = "Project name is required")
    @Size(max = 150, message = "Project name must be at most 150 characters")
    private String name;

    @NotBlank(message = "Project description is required")
    @Size(max = 2000, message = "Project description must be at most 2000 characters")
    private String description;
}

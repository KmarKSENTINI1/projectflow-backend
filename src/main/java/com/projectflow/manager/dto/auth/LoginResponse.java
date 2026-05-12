package com.projectflow.manager.dto.auth;

import com.projectflow.manager.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long employeeId;
    private String name;
    private String email;
    private Role role;
}

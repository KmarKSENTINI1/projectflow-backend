package com.projectflow.manager.service;

import com.projectflow.manager.dto.auth.LoginRequest;
import com.projectflow.manager.dto.auth.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}

package com.projectflow.manager.service.impl;

import com.projectflow.manager.dto.auth.LoginRequest;
import com.projectflow.manager.dto.auth.LoginResponse;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.exception.BadRequestException;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.security.JwtTokenProvider;
import com.projectflow.manager.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = Logger.getLogger(AuthServiceImpl.class.getName());

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(AuthenticationManager authenticationManager, EmployeeRepository employeeRepository, JwtTokenProvider jwtTokenProvider) {
        this.authenticationManager = authenticationManager;
        this.employeeRepository = employeeRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            Employee employee = employeeRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadRequestException("Invalid credentials"));

            String token = jwtTokenProvider.generateToken(employee.getEmail(), employee.getRole(), employee.getId());
            log.info("User authenticated successfully: " + employee.getEmail());

            return new LoginResponse(token, "Bearer", employee.getId(), employee.getName(), employee.getEmail(), employee.getRole());
        } catch (AuthenticationException ex) {
            log.warning("Authentication failed for user " + request.getEmail() + ": " + ex.getMessage());
            throw new BadRequestException("Invalid credentials");
        }
    }
}

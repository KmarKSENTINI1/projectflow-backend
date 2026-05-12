package com.projectflow.manager.service;

import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.dto.employee.EmployeeCreateRequest;
import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.employee.EmployeeUpdateRequest;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeCreateRequest request);
    EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request);
    void deleteEmployee(Long id);
    EmployeeResponse getEmployeeById(Long id);
    PagedResponse<EmployeeResponse> getAllEmployees(Pageable pageable);
    EmployeeResponse getByEmail(String email);
}

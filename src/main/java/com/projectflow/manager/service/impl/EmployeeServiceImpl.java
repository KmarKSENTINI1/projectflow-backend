package com.projectflow.manager.service.impl;

import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.dto.employee.EmployeeCreateRequest;
import com.projectflow.manager.dto.employee.EmployeeResponse;
import com.projectflow.manager.dto.employee.EmployeeUpdateRequest;
import com.projectflow.manager.entity.Category;
import com.projectflow.manager.entity.Employee;
import com.projectflow.manager.exception.ConflictException;
import com.projectflow.manager.exception.ResourceNotFoundException;
import com.projectflow.manager.mapper.EntityMapper;
import com.projectflow.manager.repository.CategoryRepository;
import com.projectflow.manager.repository.EmployeeRepository;
import com.projectflow.manager.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Employee email already exists");
        }

        Category category = getCategoryOrThrow(request.getCategoryId());

        Employee employee = Employee.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(com.projectflow.manager.entity.Role.EMPLOYEE)
                .category(category)
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with id: {}", saved.getId());
        return EntityMapper.toEmployeeResponse(saved);
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee existing = getEmployeeOrThrow(id);

        if (!existing.getEmail().equalsIgnoreCase(request.getEmail()) && employeeRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Employee email already exists");
        }

        Category category = getCategoryOrThrow(request.getCategoryId());

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        // Role changes via API are not allowed; role remains unchanged
        existing.setCategory(category);

        if (StringUtils.hasText(request.getPassword())) {
            existing.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Employee updated = employeeRepository.save(existing);
        log.info("Employee updated with id: {}", updated.getId());
        return EntityMapper.toEmployeeResponse(updated);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeOrThrow(id);
        employeeRepository.delete(employee);
        log.info("Employee deleted with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return EntityMapper.toEmployeeResponse(getEmployeeOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeResponse> getAllEmployees(Pageable pageable) {
        Page<EmployeeResponse> page = employeeRepository.findAll(pageable).map(EntityMapper::toEmployeeResponse);
        return PagedResponse.fromPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + email));
        return EntityMapper.toEmployeeResponse(employee);
    }

    private Employee getEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }
}

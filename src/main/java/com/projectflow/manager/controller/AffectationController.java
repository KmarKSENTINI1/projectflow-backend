package com.projectflow.manager.controller;

import com.projectflow.manager.dto.affectation.AffectationRequest;
import com.projectflow.manager.dto.affectation.AffectationResponse;
import com.projectflow.manager.dto.common.PagedResponse;
import com.projectflow.manager.service.AffectationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
public class AffectationController {

    private final AffectationService affectationService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AffectationResponse> createAffectation(@Valid @RequestBody AffectationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(affectationService.createAffectation(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponse<AffectationResponse>> getAllAffectations(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(affectationService.getAllAffectations(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<AffectationResponse> getAffectationById(@PathVariable Long id) {
        return ResponseEntity.ok(affectationService.getAffectationById(id));
    }

    @GetMapping("/by-employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<PagedResponse<AffectationResponse>> getAffectationsByEmployee(@PathVariable Long employeeId,
                                                                                          @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(affectationService.getAffectationsByEmployeeId(employeeId, pageable));
    }

    @GetMapping("/by-project/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<PagedResponse<AffectationResponse>> getAffectationsByProject(@PathVariable Long projectId,
                                                                                         @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(affectationService.getAffectationsByProjectId(projectId, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AffectationResponse> updateAffectation(@PathVariable Long id,
                                                                  @Valid @RequestBody AffectationRequest request) {
        return ResponseEntity.ok(affectationService.updateAffectation(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAffectation(@PathVariable Long id) {
        affectationService.deleteAffectation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<AffectationResponse> acceptAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(affectationService.acceptAssignment(id));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<AffectationResponse> rejectAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(affectationService.rejectAssignment(id));
    }
}

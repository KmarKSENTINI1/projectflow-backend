package com.projectflow.manager.service;

import com.projectflow.manager.dto.affectation.AffectationRequest;
import com.projectflow.manager.dto.affectation.AffectationResponse;
import com.projectflow.manager.dto.common.PagedResponse;
import org.springframework.data.domain.Pageable;

public interface AffectationService {
    AffectationResponse createAffectation(AffectationRequest request);
    AffectationResponse updateAffectation(Long id, AffectationRequest request);
    void deleteAffectation(Long id);
    AffectationResponse getAffectationById(Long id);
    PagedResponse<AffectationResponse> getAllAffectations(Pageable pageable);
    PagedResponse<AffectationResponse> getAffectationsByEmployeeId(Long employeeId, Pageable pageable);
    PagedResponse<AffectationResponse> getAffectationsByProjectId(Long projectId, Pageable pageable);
    AffectationResponse acceptAssignment(Long id);
    AffectationResponse rejectAssignment(Long id);
}

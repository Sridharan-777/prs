package com.placement.system.controller;

import com.placement.system.dto.ApiResponse;
import com.placement.system.dto.ApplicationDTO;
import com.placement.system.dto.CompanyDTO;
import com.placement.system.security.UserDetailsImpl;
import com.placement.system.service.ApplicationService;
import com.placement.system.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coordinator")
@RequiredArgsConstructor
public class PlacementCoordinatorController {

    private final CompanyService companyService;
    private final ApplicationService applicationService;

    // ─── Company Management ────────────────────────────────────────

    @PostMapping("/companies")
    public ResponseEntity<ApiResponse<CompanyDTO.CompanyResponse>> addCompany(
            @Valid @RequestBody CompanyDTO.CreateCompanyRequest request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Company added", companyService.createCompany(request, currentUser.getUsername())));
    }

    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<List<CompanyDTO.CompanyResponse>>> getAllCompanies() {
        return ResponseEntity.ok(ApiResponse.success("Companies fetched", companyService.getAllCompanies()));
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<ApiResponse<CompanyDTO.CompanyResponse>> getCompany(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Company fetched", companyService.getCompanyById(id)));
    }

    @PutMapping("/companies/{id}")
    public ResponseEntity<ApiResponse<CompanyDTO.CompanyResponse>> updateCompany(
            @PathVariable Long id,
            @RequestBody CompanyDTO.UpdateCompanyRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Company updated", companyService.updateCompany(id, request)));
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<ApiResponse<?>> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.ok(ApiResponse.success("Company deleted"));
    }

    // ─── Application Management ────────────────────────────────────

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<ApplicationDTO.ApplicationResponse>>> getAllApplications() {
        return ResponseEntity.ok(ApiResponse.success("Applications fetched", applicationService.getAllApplications()));
    }

    @GetMapping("/applications/company/{companyId}")
    public ResponseEntity<ApiResponse<List<ApplicationDTO.ApplicationResponse>>> getByCompany(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success("Applications fetched",
                applicationService.getApplicationsByCompany(companyId)));
    }

    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApiResponse<ApplicationDTO.ApplicationResponse>> updateStatus(
            @PathVariable Long applicationId,
            @RequestBody ApplicationDTO.UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                applicationService.updateApplicationStatus(applicationId, request)));
    }
}

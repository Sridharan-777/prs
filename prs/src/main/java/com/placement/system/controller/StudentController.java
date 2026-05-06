package com.placement.system.controller;

import com.placement.system.dto.ApiResponse;
import com.placement.system.dto.ApplicationDTO;
import com.placement.system.dto.CompanyDTO;
import com.placement.system.dto.StudentDTO;
import com.placement.system.security.UserDetailsImpl;
import com.placement.system.service.ApplicationService;
import com.placement.system.service.CompanyService;
import com.placement.system.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final CompanyService companyService;
    private final ApplicationService applicationService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> getProfile(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Profile fetched",
                studentService.getMyProfile(currentUser.getUsername())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> updateProfile(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestBody StudentDTO.UpdateStudentRequest request) {
        // Students cannot change their own placement status
        request.setPlacementStatus(null);
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
                studentService.updateMyProfile(currentUser.getUsername(), request)));
    }

    @GetMapping("/companies/eligible")
    public ResponseEntity<ApiResponse<List<CompanyDTO.CompanyResponse>>> getEligibleCompanies(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Eligible companies fetched",
                companyService.getEligibleCompanies(currentUser.getUsername())));
    }

    @PostMapping("/companies/{companyId}/apply")
    public ResponseEntity<ApiResponse<ApplicationDTO.ApplicationResponse>> applyForCompany(
            @PathVariable Long companyId,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Applied successfully",
                applicationService.applyForCompany(companyId, currentUser.getUsername())));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<ApplicationDTO.ApplicationResponse>>> getMyApplications(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Applications fetched",
                applicationService.getMyApplications(currentUser.getUsername())));
    }

    @DeleteMapping("/applications/{applicationId}")
    public ResponseEntity<ApiResponse<?>> withdrawApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        applicationService.withdrawApplication(applicationId, currentUser.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Application withdrawn"));
    }
}

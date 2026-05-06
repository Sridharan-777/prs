package com.placement.system.service;

import com.placement.system.dto.ApplicationDTO;

import java.util.List;

public interface ApplicationService {
    ApplicationDTO.ApplicationResponse applyForCompany(Long companyId, String studentUserId);
    List<ApplicationDTO.ApplicationResponse> getMyApplications(String studentUserId);
    List<ApplicationDTO.ApplicationResponse> getApplicationsByCompany(Long companyId);
    List<ApplicationDTO.ApplicationResponse> getAllApplications();
    ApplicationDTO.ApplicationResponse updateApplicationStatus(Long applicationId, ApplicationDTO.UpdateStatusRequest request);
    void withdrawApplication(Long applicationId, String studentUserId);
}

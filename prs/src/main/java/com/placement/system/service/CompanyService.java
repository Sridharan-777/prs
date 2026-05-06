package com.placement.system.service;

import com.placement.system.dto.CompanyDTO;

import java.util.List;

public interface CompanyService {
    CompanyDTO.CompanyResponse createCompany(CompanyDTO.CreateCompanyRequest request, String coordinatorUserId);
    CompanyDTO.CompanyResponse getCompanyById(Long id);
    List<CompanyDTO.CompanyResponse> getAllCompanies();
    List<CompanyDTO.CompanyResponse> getEligibleCompanies(String studentUserId);
    CompanyDTO.CompanyResponse updateCompany(Long id, CompanyDTO.UpdateCompanyRequest request);
    void deleteCompany(Long id);
}

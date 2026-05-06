package com.placement.system.service.impl;

import com.placement.system.dto.CompanyDTO;
import com.placement.system.entity.Company;
import com.placement.system.entity.Student;
import com.placement.system.entity.User;
import com.placement.system.exception.BadRequestException;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.CompanyRepository;
import com.placement.system.repository.StudentRepository;
import com.placement.system.repository.UserRepository;
import com.placement.system.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CompanyDTO.CompanyResponse createCompany(CompanyDTO.CreateCompanyRequest request, String coordinatorUserId) {
        User coordinator = userRepository.findByUserId(coordinatorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + coordinatorUserId));

        Company company = Company.builder()
                .name(request.getName())
                .description(request.getDescription())
                .minimumCgpa(request.getMinimumCgpa())
                .requiredSkills(request.getRequiredSkills())
                .applicationLink(request.getApplicationLink())
                .jobRole(request.getJobRole())
                .applicationDeadline(request.getApplicationDeadline())
                .active(true)
                .addedBy(coordinator)
                .build();

        return toResponse(companyRepository.save(company));
    }

    @Override
    public CompanyDTO.CompanyResponse getCompanyById(Long id) {
        return toResponse(companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id)));
    }

    @Override
    public List<CompanyDTO.CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<CompanyDTO.CompanyResponse> getEligibleCompanies(String studentUserId) {
        Student student = studentRepository.findByUserUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for: " + studentUserId));
        return companyRepository.findEligibleCompanies(student.getCgpa()).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CompanyDTO.CompanyResponse updateCompany(Long id, CompanyDTO.UpdateCompanyRequest request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));

        if (request.getName() != null) company.setName(request.getName());
        if (request.getDescription() != null) company.setDescription(request.getDescription());
        if (request.getMinimumCgpa() != null) company.setMinimumCgpa(request.getMinimumCgpa());
        if (request.getRequiredSkills() != null) company.setRequiredSkills(request.getRequiredSkills());
        if (request.getApplicationLink() != null) company.setApplicationLink(request.getApplicationLink());
        if (request.getJobRole() != null) company.setJobRole(request.getJobRole());
        if (request.getApplicationDeadline() != null) company.setApplicationDeadline(request.getApplicationDeadline());
        if (request.getActive() != null) company.setActive(request.getActive());

        return toResponse(companyRepository.save(company));
    }

    @Override
    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        companyRepository.delete(company);
    }

    public CompanyDTO.CompanyResponse toResponse(Company c) {
        return CompanyDTO.CompanyResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .minimumCgpa(c.getMinimumCgpa())
                .requiredSkills(c.getRequiredSkills())
                .applicationLink(c.getApplicationLink())
                .jobRole(c.getJobRole())
                .applicationDeadline(c.getApplicationDeadline() != null ? c.getApplicationDeadline().toString() : null)
                .active(c.isActive())
                .addedBy(c.getAddedBy() != null ? c.getAddedBy().getFullName() : null)
                .createdAt(c.getCreatedAt() != null ? c.getCreatedAt().toString() : null)
                .build();
    }
}

package com.placement.system.service.impl;

import com.placement.system.dto.ApplicationDTO;
import com.placement.system.entity.*;
import com.placement.system.entity.Application.ApplicationStatus;
import com.placement.system.entity.Student.PlacementStatus;
import com.placement.system.exception.BadRequestException;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.*;
import com.placement.system.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public ApplicationDTO.ApplicationResponse applyForCompany(Long companyId, String studentUserId) {
        Student student = studentRepository.findByUserUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for: " + studentUserId));
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + companyId));

        if (!company.isActive()) {
            throw new BadRequestException("This company is no longer accepting applications");
        }
        if (student.getCgpa() < company.getMinimumCgpa()) {
            throw new BadRequestException(
                String.format("Not eligible. Required CGPA: %.1f, Your CGPA: %.1f",
                    company.getMinimumCgpa(), student.getCgpa()));
        }
        if (applicationRepository.existsByStudentIdAndCompanyId(student.getId(), companyId)) {
            throw new BadRequestException("You have already applied to this company");
        }

        Application application = Application.builder()
                .student(student)
                .company(company)
                .status(ApplicationStatus.APPLIED)
                .build();

        // Update student placement status
        if (student.getPlacementStatus() == PlacementStatus.NOT_PLACED) {
            student.setPlacementStatus(PlacementStatus.APPLIED);
            studentRepository.save(student);
        }

        return toResponse(applicationRepository.save(application));
    }

    @Override
    public List<ApplicationDTO.ApplicationResponse> getMyApplications(String studentUserId) {
        Student student = studentRepository.findByUserUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return applicationRepository.findByStudentId(student.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ApplicationDTO.ApplicationResponse> getApplicationsByCompany(Long companyId) {
        return applicationRepository.findByCompanyId(companyId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ApplicationDTO.ApplicationResponse> getAllApplications() {
        return applicationRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApplicationDTO.ApplicationResponse updateApplicationStatus(Long applicationId,
                                                                       ApplicationDTO.UpdateStatusRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));

        ApplicationStatus newStatus;
        try {
            newStatus = ApplicationStatus.valueOf(request.getStatus());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + request.getStatus());
        }

        application.setStatus(newStatus);
        if (request.getRemarks() != null) application.setRemarks(request.getRemarks());

        // Sync student placement status
        Student student = application.getStudent();
        if (newStatus == ApplicationStatus.SELECTED) {
            student.setPlacementStatus(PlacementStatus.PLACED);
        } else if (newStatus == ApplicationStatus.SHORTLISTED) {
            student.setPlacementStatus(PlacementStatus.SHORTLISTED);
        }
        studentRepository.save(student);

        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public void withdrawApplication(Long applicationId, String studentUserId) {
        Student student = studentRepository.findByUserUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));

        if (!application.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException("You can only withdraw your own applications");
        }
        applicationRepository.delete(application);
    }

    private ApplicationDTO.ApplicationResponse toResponse(Application a) {
        return ApplicationDTO.ApplicationResponse.builder()
                .id(a.getId())
                .studentName(a.getStudent().getName())
                .registerNumber(a.getStudent().getRegisterNumber())
                .companyName(a.getCompany().getName())
                .status(a.getStatus().name())
                .remarks(a.getRemarks())
                .appliedAt(a.getAppliedAt() != null ? a.getAppliedAt().toString() : null)
                .build();
    }
}

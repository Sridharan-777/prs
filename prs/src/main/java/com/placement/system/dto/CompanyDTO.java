package com.placement.system.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

public class CompanyDTO {

    @Data
    public static class CreateCompanyRequest {
        @NotBlank(message = "Company name is required")
        private String name;

        private String description;

        @DecimalMin(value = "0.0", message = "Minimum CGPA must be >= 0.0")
        @DecimalMax(value = "10.0", message = "Minimum CGPA must be <= 10.0")
        @NotNull(message = "Minimum CGPA is required")
        private Double minimumCgpa;

        private String requiredSkills;

        @NotBlank(message = "Application link is required")
        private String applicationLink;

        private String jobRole;

        private LocalDate applicationDeadline;
    }

    @Data
    public static class UpdateCompanyRequest {
        private String name;
        private String description;

        @DecimalMin(value = "0.0")
        @DecimalMax(value = "10.0")
        private Double minimumCgpa;

        private String requiredSkills;
        private String applicationLink;
        private String jobRole;
        private LocalDate applicationDeadline;
        private Boolean active;
    }

    @Data
    @Builder
    public static class CompanyResponse {
        private Long id;
        private String name;
        private String description;
        private Double minimumCgpa;
        private String requiredSkills;
        private String applicationLink;
        private String jobRole;
        private String applicationDeadline;
        private boolean active;
        private String addedBy;
        private String createdAt;
    }
}

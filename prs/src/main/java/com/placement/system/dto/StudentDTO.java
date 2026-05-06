package com.placement.system.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

public class StudentDTO {

    @Data
    public static class CreateStudentRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Register number is required")
        private String registerNumber;

        @Email(message = "Invalid email format")
        @NotBlank(message = "Email is required")
        private String email;

        @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
        private String phoneNumber;

        @DecimalMin(value = "0.0", message = "CGPA must be >= 0.0")
        @DecimalMax(value = "10.0", message = "CGPA must be <= 10.0")
        @NotNull(message = "CGPA is required")
        private Double cgpa;

        private String skills;
        private String resumeLink;

        @NotBlank(message = "Department is required")
        private String department; // e.g., CSE

        private String tutorUserId; // optional
    }

    @Data
    public static class UpdateStudentRequest {
        private String name;

        @Email(message = "Invalid email format")
        private String email;

        @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
        private String phoneNumber;

        @DecimalMin(value = "0.0")
        @DecimalMax(value = "10.0")
        private Double cgpa;

        private String skills;
        private String resumeLink;
        private String placementStatus;
    }

    @Data
    @Builder
    public static class StudentResponse {
        private Long id;
        private String name;
        private String registerNumber;
        private String email;
        private String phoneNumber;
        private Double cgpa;
        private String skills;
        private String resumeLink;
        private String placementStatus;
        private String department;
        private String tutorName;
        private String createdAt;
    }
}

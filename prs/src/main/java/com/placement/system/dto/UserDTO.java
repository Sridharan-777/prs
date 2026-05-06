package com.placement.system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

public class UserDTO {

    @Data
    public static class CreateUserRequest {
        @NotBlank(message = "User ID is required")
        private String userId;
        @NotBlank(message = "Password is required")
        private String password;
        @NotBlank(message = "Full name is required")
        private String fullName;
        @Email(message = "Invalid email format")
        private String email;
        @NotBlank(message = "Role is required")
        private String role; // e.g., ROLE_HOD
        private String department; // e.g., CSE (optional for ADMIN)
    }

    @Data
    @Builder
    public static class UserResponse {
        private Long id;
        private String userId;
        private String fullName;
        private String email;
        private String role;
        private String department;
        private boolean active;
        private String createdAt;
    }
}

package com.placement.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class AuthDTO {

    @Data
    public static class LoginRequest {
        @NotBlank(message = "User ID is required")
        private String userId;
        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class LoginResponse {
        private String token;
        private String userId;
        private String fullName;
        private String role;
        private String department;
        private String message;

        public LoginResponse(String token, String userId, String fullName, String role, String department) {
            this.token = token;
            this.userId = userId;
            this.fullName = fullName;
            this.role = role;
            this.department = department;
            this.message = "Login successful";
        }
    }

    @Data
    public static class ChangePasswordRequest {
        @NotBlank(message = "Current password is required")
        private String currentPassword;
        @NotBlank(message = "New password is required")
        private String newPassword;
    }

    @Data
    public static class AdminResetPasswordRequest {
        @NotBlank(message = "Target user ID is required")
        private String targetUserId;
        @NotBlank(message = "New password is required")
        private String newPassword;
    }
}

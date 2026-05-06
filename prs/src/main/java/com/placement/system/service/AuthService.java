package com.placement.system.service;

import com.placement.system.dto.AuthDTO;

public interface AuthService {
    AuthDTO.LoginResponse login(AuthDTO.LoginRequest request);
    void changePassword(String currentUserId, AuthDTO.ChangePasswordRequest request);
    void adminResetPassword(AuthDTO.AdminResetPasswordRequest request);
}

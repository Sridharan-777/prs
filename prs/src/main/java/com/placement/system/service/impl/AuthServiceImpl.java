package com.placement.system.service.impl;

import com.placement.system.dto.AuthDTO;
import com.placement.system.entity.User;
import com.placement.system.exception.BadRequestException;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.UserRepository;
import com.placement.system.security.JwtUtils;
import com.placement.system.security.UserDetailsImpl;
import com.placement.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthDTO.LoginResponse login(AuthDTO.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUserId(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateToken(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        User user = userRepository.findByUserId(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String deptName = user.getDepartment() != null ? user.getDepartment().getName().name() : "ALL";

        return new AuthDTO.LoginResponse(
                jwt,
                userDetails.getUserId(),
                userDetails.getFullName(),
                userDetails.getRoleName(),
                deptName
        );
    }

    @Override
    @Transactional
    public void changePassword(String currentUserId, AuthDTO.ChangePasswordRequest request) {
        User user = userRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (request.getNewPassword().length() < 6) {
            throw new BadRequestException("New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void adminResetPassword(AuthDTO.AdminResetPasswordRequest request) {
        User user = userRepository.findByUserId(request.getTargetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found: " + request.getTargetUserId()));

        if (request.getNewPassword().length() < 6) {
            throw new BadRequestException("New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}

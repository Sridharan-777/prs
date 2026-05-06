package com.placement.system.service.impl;

import com.placement.system.dto.UserDTO;
import com.placement.system.entity.Department;
import com.placement.system.entity.Department.DepartmentName;
import com.placement.system.entity.Role;
import com.placement.system.entity.Role.RoleName;
import com.placement.system.entity.User;
import com.placement.system.exception.BadRequestException;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.DepartmentRepository;
import com.placement.system.repository.RoleRepository;
import com.placement.system.repository.UserRepository;
import com.placement.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDTO.UserResponse createUser(UserDTO.CreateUserRequest request) {
        if (userRepository.existsByUserId(request.getUserId())) {
            throw new BadRequestException("User ID already exists: " + request.getUserId());
        }
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered: " + request.getEmail());
        }

        Role role = roleRepository.findByName(RoleName.valueOf(request.getRole()))
                .orElseThrow(() -> new BadRequestException("Invalid role: " + request.getRole()));

        Department department = null;
        if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
            department = departmentRepository.findByName(DepartmentName.valueOf(request.getDepartment()))
                    .orElseThrow(() -> new BadRequestException("Invalid department: " + request.getDepartment()));
        }

        User user = User.builder()
                .userId(request.getUserId())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .role(role)
                .department(department)
                .active(true)
                .build();

        return toResponse(userRepository.save(user));
    }

    @Override
    public UserDTO.UserResponse getUserByUserId(String userId) {
        return toResponse(userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId)));
    }

    @Override
    public List<UserDTO.UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<UserDTO.UserResponse> getUsersByDepartment(String departmentName) {
        Department dept = departmentRepository.findByName(DepartmentName.valueOf(departmentName))
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentName));
        return userRepository.findByDepartmentId(dept.getId()).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deactivateUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void activateUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setActive(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        userRepository.delete(user);
    }

    public UserDTO.UserResponse toResponse(User user) {
        return UserDTO.UserResponse.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().getName().name())
                .department(user.getDepartment() != null ? user.getDepartment().getName().name() : "ALL")
                .active(user.isActive())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null)
                .build();
    }
}

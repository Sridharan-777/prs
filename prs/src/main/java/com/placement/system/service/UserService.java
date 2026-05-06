package com.placement.system.service;

import com.placement.system.dto.UserDTO;

import java.util.List;

public interface UserService {
    UserDTO.UserResponse createUser(UserDTO.CreateUserRequest request);
    UserDTO.UserResponse getUserByUserId(String userId);
    List<UserDTO.UserResponse> getAllUsers();
    List<UserDTO.UserResponse> getUsersByDepartment(String departmentName);
    void deactivateUser(String userId);
    void activateUser(String userId);
    void deleteUser(String userId);
}

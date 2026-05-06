package com.placement.system.controller;

import com.placement.system.dto.*;
import com.placement.system.service.AuthService;
import com.placement.system.service.ReportService;
import com.placement.system.service.StudentService;
import com.placement.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final StudentService studentService;
    private final AuthService authService;
    private final ReportService reportService;

    // ─── User Management ───────────────────────────────────────────

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserDTO.UserResponse>> createUser(
            @Valid @RequestBody UserDTO.CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", userService.createUser(request)));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDTO.UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success("Users fetched", userService.getAllUsers()));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<UserDTO.UserResponse>> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success("User fetched", userService.getUserByUserId(userId)));
    }

    @PutMapping("/users/{userId}/deactivate")
    public ResponseEntity<ApiResponse<?>> deactivateUser(@PathVariable String userId) {
        userService.deactivateUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User deactivated: " + userId));
    }

    @PutMapping("/users/{userId}/activate")
    public ResponseEntity<ApiResponse<?>> activateUser(@PathVariable String userId) {
        userService.activateUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User activated: " + userId));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User deleted: " + userId));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(
            @Valid @RequestBody AuthDTO.AdminResetPasswordRequest request) {
        authService.adminResetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password reset for user: " + request.getTargetUserId()));
    }

    // ─── Student Management ────────────────────────────────────────

    @PostMapping("/students")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> createStudent(
            @Valid @RequestBody StudentDTO.CreateStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student created", studentService.createStudent(request)));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<StudentDTO.StudentResponse>>> getAllStudents() {
        return ResponseEntity.ok(ApiResponse.success("Students fetched", studentService.getAllStudents()));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched", studentService.getStudentById(id)));
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDTO.UpdateStudentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Student updated", studentService.updateStudent(id, request)));
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<ApiResponse<?>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted"));
    }

    // ─── Reports ───────────────────────────────────────────────────

    @GetMapping("/reports/all")
    public ResponseEntity<ApiResponse<ReportDTO>> getAllReport() {
        return ResponseEntity.ok(ApiResponse.success("All-department report", reportService.getAllDepartmentsReport()));
    }

    @GetMapping("/reports/{department}")
    public ResponseEntity<ApiResponse<ReportDTO>> getDeptReport(@PathVariable String department) {
        return ResponseEntity.ok(ApiResponse.success("Department report", reportService.getDepartmentReport(department.toUpperCase())));
    }
}

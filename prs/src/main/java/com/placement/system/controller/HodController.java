package com.placement.system.controller;

import com.placement.system.dto.ApiResponse;
import com.placement.system.dto.ReportDTO;
import com.placement.system.dto.StudentDTO;
import com.placement.system.entity.User;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.UserRepository;
import com.placement.system.security.UserDetailsImpl;
import com.placement.system.service.ReportService;
import com.placement.system.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hod")
@RequiredArgsConstructor
public class HodController {

    private final StudentService studentService;
    private final ReportService reportService;
    private final UserRepository userRepository;

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<StudentDTO.StudentResponse>>> getDeptStudents(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        String dept = resolveDept(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Students fetched", studentService.getStudentsByDepartment(dept)));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched", studentService.getStudentById(id)));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<ReportDTO>> getDeptReport(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        String dept = resolveDept(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Department report", reportService.getDepartmentReport(dept)));
    }

    private String resolveDept(UserDetailsImpl user) {
        User dbUser = userRepository.findByUserId(user.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (dbUser.getDepartment() == null) {
            throw new ResourceNotFoundException("No department assigned to this user");
        }
        return dbUser.getDepartment().getName().name();
    }
}

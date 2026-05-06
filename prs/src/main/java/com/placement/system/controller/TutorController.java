package com.placement.system.controller;

import com.placement.system.dto.ApiResponse;
import com.placement.system.dto.StudentDTO;
import com.placement.system.security.UserDetailsImpl;
import com.placement.system.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tutor")
@RequiredArgsConstructor
public class TutorController {

    private final StudentService studentService;

    @GetMapping("/my-wards")
    public ResponseEntity<ApiResponse<List<StudentDTO.StudentResponse>>> getMyWards(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Wards fetched",
                studentService.getMyWards(currentUser.getUsername())));
    }

    @GetMapping("/my-wards/{id}")
    public ResponseEntity<ApiResponse<StudentDTO.StudentResponse>> getWardById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        // Fetch the student — service handles access; tutor sees only their ward
        List<StudentDTO.StudentResponse> wards = studentService.getMyWards(currentUser.getUsername());
        return wards.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .map(s -> ResponseEntity.ok(ApiResponse.success("Ward fetched", s)))
                .orElse(ResponseEntity.status(403)
                        .body(ApiResponse.error("This student is not your ward")));
    }
}

package com.placement.system.service;

import com.placement.system.dto.StudentDTO;

import java.util.List;

public interface StudentService {
    StudentDTO.StudentResponse createStudent(StudentDTO.CreateStudentRequest request);
    StudentDTO.StudentResponse getStudentById(Long id);
    StudentDTO.StudentResponse getStudentByRegisterNumber(String registerNumber);
    StudentDTO.StudentResponse getMyProfile(String userId);
    List<StudentDTO.StudentResponse> getAllStudents();
    List<StudentDTO.StudentResponse> getStudentsByDepartment(String departmentName);
    List<StudentDTO.StudentResponse> getMyWards(String tutorUserId);
    StudentDTO.StudentResponse updateStudent(Long id, StudentDTO.UpdateStudentRequest request);
    StudentDTO.StudentResponse updateMyProfile(String userId, StudentDTO.UpdateStudentRequest request);
    void deleteStudent(Long id);
}

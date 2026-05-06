package com.placement.system.service.impl;

import com.placement.system.dto.StudentDTO;
import com.placement.system.entity.*;
import com.placement.system.entity.Department.DepartmentName;
import com.placement.system.entity.Role.RoleName;
import com.placement.system.entity.Student.PlacementStatus;
import com.placement.system.exception.BadRequestException;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.*;
import com.placement.system.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public StudentDTO.StudentResponse createStudent(StudentDTO.CreateStudentRequest request) {
        if (studentRepository.existsByRegisterNumber(request.getRegisterNumber())) {
            throw new BadRequestException("Register number already exists: " + request.getRegisterNumber());
        }
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists: " + request.getEmail());
        }

        Department dept = departmentRepository.findByName(DepartmentName.valueOf(request.getDepartment()))
                .orElseThrow(() -> new BadRequestException("Invalid department: " + request.getDepartment()));

        User tutor = null;
        if (request.getTutorUserId() != null && !request.getTutorUserId().isBlank()) {
            tutor = userRepository.findByUserId(request.getTutorUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Tutor not found: " + request.getTutorUserId()));
            if (!tutor.getRole().getName().equals(RoleName.ROLE_TUTOR)) {
                throw new BadRequestException("Specified user is not a Tutor");
            }
        }

        Student student = Student.builder()
                .name(request.getName())
                .registerNumber(request.getRegisterNumber())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .cgpa(request.getCgpa())
                .skills(request.getSkills())
                .resumeLink(request.getResumeLink())
                .department(dept)
                .tutor(tutor)
                .placementStatus(PlacementStatus.NOT_PLACED)
                .build();

        return toResponse(studentRepository.save(student));
    }

    @Override
    public StudentDTO.StudentResponse getStudentById(Long id) {
        return toResponse(studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id)));
    }

    @Override
    public StudentDTO.StudentResponse getStudentByRegisterNumber(String registerNumber) {
        return toResponse(studentRepository.findByRegisterNumber(registerNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + registerNumber)));
    }

    @Override
    public StudentDTO.StudentResponse getMyProfile(String userId) {
        Student student = studentRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + userId));
        return toResponse(student);
    }

    @Override
    public List<StudentDTO.StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<StudentDTO.StudentResponse> getStudentsByDepartment(String departmentName) {
        Department dept = departmentRepository.findByName(DepartmentName.valueOf(departmentName))
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentName));
        return studentRepository.findByDepartmentId(dept.getId()).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<StudentDTO.StudentResponse> getMyWards(String tutorUserId) {
        User tutor = userRepository.findByUserId(tutorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor not found: " + tutorUserId));
        return studentRepository.findByTutorId(tutor.getId()).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StudentDTO.StudentResponse updateStudent(Long id, StudentDTO.UpdateStudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        applyUpdates(student, request);
        return toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentDTO.StudentResponse updateMyProfile(String userId, StudentDTO.UpdateStudentRequest request) {
        Student student = studentRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not linked to user: " + userId));
        applyUpdates(student, request);
        return toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
    }

    private void applyUpdates(Student student, StudentDTO.UpdateStudentRequest request) {
        if (request.getName() != null) student.setName(request.getName());
        if (request.getEmail() != null) student.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) student.setPhoneNumber(request.getPhoneNumber());
        if (request.getCgpa() != null) student.setCgpa(request.getCgpa());
        if (request.getSkills() != null) student.setSkills(request.getSkills());
        if (request.getResumeLink() != null) student.setResumeLink(request.getResumeLink());
        if (request.getPlacementStatus() != null) {
            try {
                student.setPlacementStatus(PlacementStatus.valueOf(request.getPlacementStatus()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid placement status: " + request.getPlacementStatus());
            }
        }
    }

    public StudentDTO.StudentResponse toResponse(Student s) {
        return StudentDTO.StudentResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .registerNumber(s.getRegisterNumber())
                .email(s.getEmail())
                .phoneNumber(s.getPhoneNumber())
                .cgpa(s.getCgpa())
                .skills(s.getSkills())
                .resumeLink(s.getResumeLink())
                .placementStatus(s.getPlacementStatus().name())
                .department(s.getDepartment().getName().name())
                .tutorName(s.getTutor() != null ? s.getTutor().getFullName() : null)
                .createdAt(s.getCreatedAt() != null ? s.getCreatedAt().toString() : null)
                .build();
    }
}

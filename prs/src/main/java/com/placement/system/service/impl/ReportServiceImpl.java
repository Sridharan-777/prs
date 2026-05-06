package com.placement.system.service.impl;

import com.placement.system.dto.ReportDTO;
import com.placement.system.dto.StudentDTO;
import com.placement.system.entity.Department;
import com.placement.system.entity.Department.DepartmentName;
import com.placement.system.entity.Student.PlacementStatus;
import com.placement.system.exception.ResourceNotFoundException;
import com.placement.system.repository.DepartmentRepository;
import com.placement.system.repository.StudentRepository;
import com.placement.system.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final StudentServiceImpl studentService;

    @Override
    public ReportDTO getDepartmentReport(String departmentName) {
        Department dept = departmentRepository.findByName(DepartmentName.valueOf(departmentName))
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentName));

        long total = studentRepository.countByDepartmentId(dept.getId());
        long placed = studentRepository.countByDepartmentIdAndPlacementStatus(dept.getId(), PlacementStatus.PLACED);
        long applied = studentRepository.countByDepartmentIdAndPlacementStatus(dept.getId(), PlacementStatus.APPLIED);
        long shortlisted = studentRepository.countByDepartmentIdAndPlacementStatus(dept.getId(), PlacementStatus.SHORTLISTED);
        long notPlaced = studentRepository.countByDepartmentIdAndPlacementStatus(dept.getId(), PlacementStatus.NOT_PLACED);

        List<StudentDTO.StudentResponse> students = studentRepository.findByDepartmentId(dept.getId())
                .stream().map(studentService::toResponse).collect(Collectors.toList());

        double percentage = total > 0 ? (placed * 100.0 / total) : 0.0;

        return ReportDTO.builder()
                .department(departmentName)
                .totalStudents(total)
                .placedStudents(placed)
                .notPlacedStudents(notPlaced)
                .appliedStudents(applied)
                .shortlistedStudents(shortlisted)
                .placementPercentage(Math.round(percentage * 100.0) / 100.0)
                .studentDetails(students)
                .build();
    }

    @Override
    public ReportDTO getAllDepartmentsReport() {
        Map<String, ReportDTO.DepartmentSummary> summaryMap = new HashMap<>();

        for (DepartmentName deptName : DepartmentName.values()) {
            departmentRepository.findByName(deptName).ifPresent(dept -> {
                long total = studentRepository.countByDepartmentId(dept.getId());
                long placed = studentRepository.countByDepartmentIdAndPlacementStatus(dept.getId(), PlacementStatus.PLACED);
                double pct = total > 0 ? Math.round((placed * 100.0 / total) * 100.0) / 100.0 : 0.0;

                summaryMap.put(deptName.name(), ReportDTO.DepartmentSummary.builder()
                        .department(deptName.name())
                        .totalStudents(total)
                        .placedStudents(placed)
                        .placementPercentage(pct)
                        .build());
            });
        }

        long grandTotal = summaryMap.values().stream().mapToLong(ReportDTO.DepartmentSummary::getTotalStudents).sum();
        long grandPlaced = summaryMap.values().stream().mapToLong(ReportDTO.DepartmentSummary::getPlacedStudents).sum();
        double overallPct = grandTotal > 0 ? Math.round((grandPlaced * 100.0 / grandTotal) * 100.0) / 100.0 : 0.0;

        return ReportDTO.builder()
                .department("ALL")
                .totalStudents(grandTotal)
                .placedStudents(grandPlaced)
                .placementPercentage(overallPct)
                .departmentWiseSummary(summaryMap)
                .build();
    }
}

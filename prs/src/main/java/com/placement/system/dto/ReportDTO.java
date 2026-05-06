package com.placement.system.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class ReportDTO {

    private String department;
    private long totalStudents;
    private long placedStudents;
    private long notPlacedStudents;
    private long appliedStudents;
    private long shortlistedStudents;
    private double placementPercentage;
    private List<StudentDTO.StudentResponse> studentDetails;

    // For all-department report
    private Map<String, DepartmentSummary> departmentWiseSummary;

    @Data
    @Builder
    public static class DepartmentSummary {
        private String department;
        private long totalStudents;
        private long placedStudents;
        private double placementPercentage;
    }
}

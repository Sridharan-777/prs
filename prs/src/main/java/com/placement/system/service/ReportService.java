package com.placement.system.service;

import com.placement.system.dto.ReportDTO;

public interface ReportService {
    ReportDTO getDepartmentReport(String departmentName);
    ReportDTO getAllDepartmentsReport();
}

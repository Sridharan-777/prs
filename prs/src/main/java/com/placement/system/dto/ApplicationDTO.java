package com.placement.system.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

public class ApplicationDTO {

    @Data
    @Builder
    public static class ApplicationResponse {
        private Long id;
        private String studentName;
        private String registerNumber;
        private String companyName;
        private String status;
        private String remarks;
        private String appliedAt;
    }

    @Data
    public static class UpdateStatusRequest {
        private String status; // APPLIED, SHORTLISTED, REJECTED, SELECTED
        private String remarks;
    }
}

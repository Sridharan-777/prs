package com.placement.system.repository;

import com.placement.system.entity.Application;
import com.placement.system.entity.Application.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentId(Long studentId);
    List<Application> findByCompanyId(Long companyId);
    Optional<Application> findByStudentIdAndCompanyId(Long studentId, Long companyId);
    boolean existsByStudentIdAndCompanyId(Long studentId, Long companyId);
    List<Application> findByStudentIdAndStatus(Long studentId, ApplicationStatus status);
    List<Application> findByCompanyIdAndStatus(Long companyId, ApplicationStatus status);
}

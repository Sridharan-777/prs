package com.placement.system.repository;

import com.placement.system.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findByActiveTrue();

    @Query("SELECT c FROM Company c WHERE c.active = true AND c.minimumCgpa <= :cgpa")
    List<Company> findEligibleCompanies(@Param("cgpa") Double cgpa);

    List<Company> findByAddedById(Long userId);
}

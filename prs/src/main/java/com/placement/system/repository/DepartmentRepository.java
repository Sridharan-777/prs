package com.placement.system.repository;

import com.placement.system.entity.Department;
import com.placement.system.entity.Department.DepartmentName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByName(DepartmentName name);
}

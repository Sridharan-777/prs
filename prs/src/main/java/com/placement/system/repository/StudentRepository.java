package com.placement.system.repository;

import com.placement.system.entity.Student;
import com.placement.system.entity.Student.PlacementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRegisterNumber(String registerNumber);
    Optional<Student> findByEmail(String email);
    Optional<Student> findByUserUserId(String userId); // looks up by user.userId string
    boolean existsByRegisterNumber(String registerNumber);
    boolean existsByEmail(String email);

    List<Student> findByDepartmentId(Long departmentId);
    List<Student> findByTutorId(Long tutorId);
    List<Student> findByDepartmentIdAndPlacementStatus(Long departmentId, PlacementStatus status);

    @Query("SELECT s FROM Student s WHERE s.cgpa >= :minCgpa AND s.department.id = :deptId")
    List<Student> findEligibleStudentsByDept(@Param("minCgpa") Double minCgpa, @Param("deptId") Long deptId);

    @Query("SELECT s FROM Student s WHERE s.cgpa >= :minCgpa")
    List<Student> findEligibleStudents(@Param("minCgpa") Double minCgpa);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.department.id = :deptId AND s.placementStatus = :status")
    long countByDepartmentIdAndPlacementStatus(@Param("deptId") Long deptId, @Param("status") PlacementStatus status);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.department.id = :deptId")
    long countByDepartmentId(@Param("deptId") Long deptId);
}

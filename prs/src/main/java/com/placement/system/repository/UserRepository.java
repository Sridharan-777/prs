package com.placement.system.repository;

import com.placement.system.entity.Role.RoleName;
import com.placement.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserId(String userId);
    boolean existsByUserId(String userId);
    boolean existsByEmail(String email);
    List<User> findByDepartmentId(Long departmentId);
    List<User> findByRoleName(RoleName roleName);
    List<User> findByDepartmentIdAndRoleName(Long departmentId, RoleName roleName);
}

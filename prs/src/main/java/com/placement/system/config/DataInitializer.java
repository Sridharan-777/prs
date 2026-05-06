package com.placement.system.config;

import com.placement.system.entity.*;
import com.placement.system.entity.Department.DepartmentName;
import com.placement.system.entity.Role.RoleName;
import com.placement.system.entity.Student.PlacementStatus;
import com.placement.system.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        initRoles();
        initDepartments();
        initAdminAndCoordinator();
        initHods();
        initTutors();
        initStudents();
        log.info("✅ Database seeded successfully.");
    }

    private void initRoles() {
        for (RoleName r : RoleName.values()) {
            if (roleRepository.findByName(r).isEmpty()) {
                roleRepository.save(Role.builder().name(r).build());
            }
        }
    }

    private void initDepartments() {
        for (DepartmentName d : DepartmentName.values()) {
            if (departmentRepository.findByName(d).isEmpty()) {
                departmentRepository.save(Department.builder().name(d).build());
            }
        }
    }

    private void initAdminAndCoordinator() {
        Role adminRole = role(RoleName.ROLE_ADMIN);
        Role coordRole = role(RoleName.ROLE_PLACEMENT_COORDINATOR);

        createUser("ADMIN001", "Admin@123", "System Administrator", "admin@placement.edu", adminRole, null);
        createUser("COORD001", "Coord@123", "Mr. Placement Coordinator", "coordinator@placement.edu", coordRole, null);
    }

    private void initHods() {
        Role hodRole = role(RoleName.ROLE_HOD);
        createUser("HOD001", "Hod@123", "Dr. Anbu Selvan",    "hod.cse@placement.edu",   hodRole, dept(DepartmentName.CSE));
        createUser("HOD002", "Hod@123", "Dr. Priya Rajan",    "hod.ece@placement.edu",   hodRole, dept(DepartmentName.ECE));
        createUser("HOD003", "Hod@123", "Dr. Karthik Kumar",  "hod.mech@placement.edu",  hodRole, dept(DepartmentName.MECH));
        createUser("HOD004", "Hod@123", "Dr. Meena Devi",     "hod.civil@placement.edu", hodRole, dept(DepartmentName.CIVIL));
        createUser("HOD005", "Hod@123", "Dr. Suresh Babu",    "hod.eee@placement.edu",   hodRole, dept(DepartmentName.EEE));
    }

    private void initTutors() {
        Role tutorRole = role(RoleName.ROLE_TUTOR);
        createUser("TUT001", "Tutor@123", "Mr. Rajesh Pandian",   "tutor1.cse@placement.edu",  tutorRole, dept(DepartmentName.CSE));
        createUser("TUT002", "Tutor@123", "Ms. Kavitha Lakshmi",  "tutor2.ece@placement.edu",  tutorRole, dept(DepartmentName.ECE));
        createUser("TUT003", "Tutor@123", "Mr. Senthil Nathan",   "tutor3.mech@placement.edu", tutorRole, dept(DepartmentName.MECH));
        createUser("TUT004", "Tutor@123", "Ms. Divya Bharathi",   "tutor4.civil@placement.edu",tutorRole, dept(DepartmentName.CIVIL));
        createUser("TUT005", "Tutor@123", "Mr. Arun Prakash",     "tutor5.eee@placement.edu",  tutorRole, dept(DepartmentName.EEE));
    }

    private void initStudents() {
        Role studentRole = role(RoleName.ROLE_STUDENT);

        // Student users (needed for profile/apply login)
        User su1 = createUser("STU001", "Student@123", "Aakash Sharma",   "aakash@student.edu",   studentRole, dept(DepartmentName.CSE));
        User su2 = createUser("STU002", "Student@123", "Bharathi Devi",   "bharathi@student.edu", studentRole, dept(DepartmentName.ECE));
        User su3 = createUser("STU003", "Student@123", "Chandru Murugan", "chandru@student.edu",  studentRole, dept(DepartmentName.MECH));
        User su4 = createUser("STU004", "Student@123", "Deepika Nair",    "deepika@student.edu",  studentRole, dept(DepartmentName.CIVIL));
        User su5 = createUser("STU005", "Student@123", "Elan Chezhian",   "elan@student.edu",     studentRole, dept(DepartmentName.EEE));

        User tut1 = userRepository.findByUserId("TUT001").orElse(null);
        User tut2 = userRepository.findByUserId("TUT002").orElse(null);
        User tut3 = userRepository.findByUserId("TUT003").orElse(null);
        User tut4 = userRepository.findByUserId("TUT004").orElse(null);
        User tut5 = userRepository.findByUserId("TUT005").orElse(null);

        createStudent("21CS001", "Aakash Sharma",   "aakash@student.edu",   "9876543001", 8.7,
            "Java, Spring Boot, React", PlacementStatus.NOT_PLACED, dept(DepartmentName.CSE),  su1, tut1);
        createStudent("21EC002", "Bharathi Devi",   "bharathi@student.edu", "9876543002", 7.9,
            "Embedded Systems, VLSI, Python", PlacementStatus.APPLIED, dept(DepartmentName.ECE), su2, tut2);
        createStudent("21ME003", "Chandru Murugan", "chandru@student.edu",  "9876543003", 8.2,
            "AutoCAD, CATIA, Manufacturing", PlacementStatus.SHORTLISTED, dept(DepartmentName.MECH), su3, tut3);
        createStudent("21CV004", "Deepika Nair",    "deepika@student.edu",  "9876543004", 7.5,
            "Structural Analysis, AutoCAD", PlacementStatus.NOT_PLACED, dept(DepartmentName.CIVIL), su4, tut4);
        createStudent("21EE005", "Elan Chezhian",   "elan@student.edu",     "9876543005", 9.1,
            "Power Electronics, MATLAB, PLC", PlacementStatus.PLACED, dept(DepartmentName.EEE), su5, tut5);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Role role(RoleName name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Role not found: " + name));
    }

    private Department dept(DepartmentName name) {
        return departmentRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Dept not found: " + name));
    }

    private User createUser(String userId, String rawPwd, String fullName,
                             String email, Role role, Department dept) {
        if (userRepository.findByUserId(userId).isPresent()) {
            return userRepository.findByUserId(userId).get();
        }
        User u = User.builder()
                .userId(userId)
                .password(passwordEncoder.encode(rawPwd))
                .fullName(fullName)
                .email(email)
                .role(role)
                .department(dept)
                .active(true)
                .build();
        User saved = userRepository.save(u);
        log.info("Created user {} ({})", userId, role.getName());
        return saved;
    }

    private void createStudent(String regNo, String name, String email, String phone,
                                double cgpa, String skills, PlacementStatus status,
                                Department dept, User userAcct, User tutor) {
        if (studentRepository.existsByRegisterNumber(regNo)) return;
        Student s = Student.builder()
                .registerNumber(regNo)
                .name(name)
                .email(email)
                .phoneNumber(phone)
                .cgpa(cgpa)
                .skills(skills)
                .placementStatus(status)
                .department(dept)
                .user(userAcct)
                .tutor(tutor)
                .build();
        studentRepository.save(s);
        log.info("Created student {} ({})", regNo, name);
    }
}

package com.example.lhubackend.config;

import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createDefaultUsers();
    }

    private void createDefaultUsers() {
        log.info("Initializing RBAC test users...");

        // R1: 系統管理員 (SYSTEM_ADMIN) - studentId: admin
        createOrUpdateUser("admin", "系統管理員", "admin@lhu.edu.tw", "admin123", 
            "資訊管理處", User.Gender.男, User.Role.SYSTEM_ADMIN, null);

        // R2: 校級管理員 (CAMPUS_ADMIN) - studentId: campus
        createOrUpdateUser("campus", "校級管理員", "campus@lhu.edu.tw", "campus123", 
            "教務處", User.Gender.女, User.Role.CAMPUS_ADMIN, null);

        // R3: 單位管理員 (DEPARTMENT_ADMIN) - studentId: dept
        createOrUpdateUser("dept", "資工系管理員", "dept@lhu.edu.tw", "dept123", 
            "資訊工程系", User.Gender.男, User.Role.DEPARTMENT_ADMIN, null);

        // R4: 教師/職員 (TEACHER_STAFF) - studentId: teacher
        createOrUpdateUser("teacher", "張教授", "teacher@lhu.edu.tw", "teacher123", 
            "資訊工程系", User.Gender.男, User.Role.TEACHER_STAFF, null);

        // R5: 學生 (STUDENT) - studentId: student
        createOrUpdateUser("student", "王小明", "student@lhu.edu.tw", "student123", 
            "資訊工程系", User.Gender.男, User.Role.STUDENT, "大三");

        // 保留舊測試帳號 123 (設為系統管理員)
        createOrUpdateUser("123", "測試管理員", "123@test.com", "123", 
            "測試部門", User.Gender.男, User.Role.SYSTEM_ADMIN, null);

        log.info("========================================");
        log.info("✅ RBAC測試帳號初始化完成!");
        log.info("========================================");
        log.info("📋 測試帳號清單:");
        log.info("  🏛️  R1 系統管理員: admin / admin123");
        log.info("  🧑‍💼 R2 校級管理員: campus / campus123");
        log.info("  🏢 R3 單位管理員: dept / dept123");
        log.info("  👨‍🏫 R4 教師職員: teacher / teacher123");
        log.info("  🎒 R5 學生: student / student123");
        log.info("  🔧 測試帳號: 123 / 123");
        log.info("========================================");
    }

    private void createOrUpdateUser(String studentId, String username, String email, String password,
                                    String department, User.Gender gender, User.Role role, String grade) {
        User user = userRepository.findByStudentId(studentId).orElse(null);
        
        if (user == null) {
            // 建立新使用者
            user = User.builder()
                    .studentId(studentId)
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .department(department)
                    .gender(gender)
                    .role(role)
                    .grade(grade)
                    .build();
            log.info("✓ 建立新帳號: {} ({})", studentId, role);
        } else {
            // 更新現有使用者
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setDepartment(department);
            user.setGender(gender);
            user.setRole(role);
            if (grade != null) {
                user.setGrade(grade);
            }
            log.info("✓ 更新帳號: {} -> {} ({})", studentId, username, role);
        }
        
        userRepository.save(user);
    }
}

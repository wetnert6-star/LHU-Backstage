package com.example.lhubackend.controller;

import com.example.lhubackend.entity.User;
import com.example.lhubackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "使用者管理", description = "使用者帳號管理相關API")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/init-admin")
    @Operation(summary = "初始化管理員帳號", description = "創建或更新管理員帳號")
    public ResponseEntity<String> initializeAdmin() {
        try {
            Optional<User> existingAdmin = userService.getUserByUsername("admin");
            if (existingAdmin.isPresent()) {
                User user = existingAdmin.get();
                user.setRole(User.Role.SYSTEM_ADMIN);
                userService.saveUser(user);
                return ResponseEntity.ok("現有 admin 帳號已設為系統管理員");
            }
            
            Optional<User> testUser = userService.getUserByUsername("123");
            if (testUser.isPresent()) {
                User user = testUser.get();
                user.setRole(User.Role.SYSTEM_ADMIN);
                userService.saveUser(user);
                return ResponseEntity.ok("用戶 123 已設為系統管理員");
            }
            
            User admin = new User();
            admin.setUsername("系統管理員");
            admin.setEmail("admin@lhu.edu.tw");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.SYSTEM_ADMIN);
            admin.setStudentId("ADMIN001");
            admin.setGender(User.Gender.男);
            admin.setDepartment("系統部門");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            
            userService.saveUser(admin);
            return ResponseEntity.ok("管理員帳號創建成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("創建管理員失敗: " + e.getMessage());
        }
    }


    @GetMapping("/debug-db")
    @Operation(summary = "資料庫除錯資訊")
    public ResponseEntity<String> debugDatabase() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok("資料庫連接正常,共有 " + users.size() + " 個用戶");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("資料庫錯誤: " + e.getMessage());
        }
    }

    @GetMapping
    @Operation(summary = "獲取所有使用者列表")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            if (users == null) {
                users = List.of();
            }
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "使用者列表獲取成功",
                "data", users
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "message", "獲取使用者列表失敗: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根據ID獲取使用者")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新使用者資料")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody User userDetails) {
        try {
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "刪除使用者")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/statistics")
    @Operation(summary = "使用者統計")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    public ResponseEntity<?> getUserStatistics() {
        try {
            List<User> allUsers = userService.getAllUsers();
            if (allUsers == null) {
                allUsers = List.of();
            }
            
            long totalUsers = allUsers.size();
            long systemAdminUsers = allUsers.stream()
                .filter(user -> user.getRole() != null && user.getRole() == User.Role.SYSTEM_ADMIN)
                .count();
            long campusAdminUsers = allUsers.stream()
                .filter(user -> user.getRole() != null && user.getRole() == User.Role.CAMPUS_ADMIN)
                .count();
            long deptAdminUsers = allUsers.stream()
                .filter(user -> user.getRole() != null && user.getRole() == User.Role.DEPARTMENT_ADMIN)
                .count();
            long teacherStaffUsers = allUsers.stream()
                .filter(user -> user.getRole() != null && user.getRole() == User.Role.TEACHER_STAFF)
                .count();
            long studentUsers = allUsers.stream()
                .filter(user -> user.getRole() != null && user.getRole() == User.Role.STUDENT)
                .count();

            Map<String, Object> statsData = new java.util.HashMap<>();
            statsData.put("totalUsers", totalUsers);
            statsData.put("systemAdminUsers", systemAdminUsers);
            statsData.put("campusAdminUsers", campusAdminUsers);
            statsData.put("deptAdminUsers", deptAdminUsers);
            statsData.put("teacherStaffUsers", teacherStaffUsers);
            statsData.put("studentUsers", studentUsers);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "統計資料獲取成功",
                "data", statsData
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "message", "獲取統計資料失敗: " + e.getMessage()
            ));
        }
    }
}

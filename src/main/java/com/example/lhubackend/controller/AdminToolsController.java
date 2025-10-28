package com.example.lhubackend.controller;

import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理員工具 Controller - 用於一次性的資料修復任務
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/tools")
@RequiredArgsConstructor
public class AdminToolsController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 修復使用者密碼為 BCrypt 格式
     */
    @PostMapping("/fix-password")
    public ResponseEntity<ApiResponse<Void>> fixUserPassword(
            @RequestBody Map<String, String> request) {
        
        String studentId = request.get("studentId");
        String plainPassword = request.get("password");
        
        if (studentId == null || plainPassword == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("studentId 和 password 參數不能為空"));
        }
        
        try {
            User user = userRepository.findByStudentId(studentId)
                    .orElseThrow(() -> new RuntimeException("找不到使用者: " + studentId));
            
            // 生成 BCrypt 密碼哈希
            String bcryptHash = passwordEncoder.encode(plainPassword);
            
            // 更新密碼
            user.setPassword(bcryptHash);
            userRepository.save(user);
            
            log.info("已將使用者 {} 的密碼更新為 BCrypt 格式", studentId);
            
            String message = String.format("使用者 %s 的密碼已成功更新為 BCrypt 格式", studentId);
            return ResponseEntity.ok(ApiResponse.success(message));
            
        } catch (Exception e) {
            log.error("修復密碼失敗: ", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("修復密碼失敗: " + e.getMessage()));
        }
    }
    
    /**
     * 檢查使用者密碼格式
     */
    @GetMapping("/check-password/{studentId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkPasswordFormat(
            @PathVariable String studentId) {
        
        try {
            User user = userRepository.findByStudentId(studentId)
                    .orElseThrow(() -> new RuntimeException("找不到使用者: " + studentId));
            
            String password = user.getPassword();
            boolean isBCrypt = password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
            
            Map<String, Object> result = Map.of(
                    "studentId", studentId,
                    "username", user.getUsername(),
                    "passwordLength", password.length(),
                    "isBCryptFormat", isBCrypt,
                    "passwordStart", password.length() > 10 ? password.substring(0, 10) + "..." : password
            );
            
            return ResponseEntity.ok(ApiResponse.success("密碼格式檢查完成", result));
            
        } catch (Exception e) {
            log.error("檢查密碼格式失敗: ", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("檢查密碼格式失敗: " + e.getMessage()));
        }
    }
}

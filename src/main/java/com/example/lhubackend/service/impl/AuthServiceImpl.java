package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.request.ForgotPasswordRequest;
import com.example.lhubackend.dto.request.LoginRequest;
import com.example.lhubackend.dto.request.ResetPasswordRequest;
import com.example.lhubackend.dto.request.UpdatePasswordRequest;
import com.example.lhubackend.dto.RegisterRequest;
import com.example.lhubackend.dto.response.LoginResponse;
import com.example.lhubackend.dto.response.RegisterResponse;
import com.example.lhubackend.dto.response.UserInfoResponse;
import com.example.lhubackend.entity.PasswordResetToken;
import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.PasswordResetTokenRepository;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.AuthService;
import com.example.lhubackend.service.CaptchaService;
import com.example.lhubackend.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final CaptchaService captchaService;

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("User login attempt: {}", request.getStudentId());
        log.info("Request details - studentId: {}, password length: {}, captchaCode: {}, captchaUuid: {}", 
                request.getStudentId(), 
                request.getPassword() != null ? request.getPassword().length() : 0,
                request.getCaptchaCode(),
                request.getCaptchaUuid());
        
        // 驗證驗證碼
        boolean captchaValid = captchaService.verifyCaptcha(request.getCaptchaUuid(), request.getCaptchaCode());
        log.info("Captcha verification result: {}", captchaValid);
        if (!captchaValid) {
            throw new BadCredentialsException("驗證碼錯誤或已過期");
        }
        
        // 查詢使用者（使用學號）
        User user = userRepository.findByStudentId(request.getStudentId())
                .orElseThrow(() -> {
                    log.error("User not found with studentId: {}", request.getStudentId());
                    return new BadCredentialsException("學號或密碼錯誤");
                });
        
        log.info("User found - id: {}, username: {}, role: {}, password hash length: {}", 
                user.getId(), user.getUsername(), user.getRole(), 
                user.getPassword() != null ? user.getPassword().length() : 0);

        // 驗證密碼
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        log.info("Password verification result: {}, input password: {}, stored hash starts with: {}", 
                passwordMatches, 
                request.getPassword(),
                user.getPassword() != null && user.getPassword().length() > 10 ? user.getPassword().substring(0, 10) : "null");
        
        if (!passwordMatches) {
            log.error("Password mismatch for user: {}", request.getStudentId());
            throw new BadCredentialsException("學號或密碼錯誤");
        }

        // 生成 JWT token （使用學號作為 token 中的 username）
        String token = jwtTokenUtil.generateToken(
                user.getStudentId(), // 使用學號作為 token 中的 username
                user.getRole().name(), 
                user.getId(),
                user.getStudentId()
        );

        // 建立使用者資訊
        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername()) // 顯示姓名
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();

        log.info("User login successful: {}", user.getStudentId());

        return LoginResponse.builder()
                .token(token)
                .expiresIn(jwtTokenUtil.getExpirationTime())
                .userInfo(userInfo)
                .build();
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        // 檢查學號是否已存在
        if (userRepository.existsByStudentId(request.getStudentId())) {
            throw new BadCredentialsException("學號已存在");
        }

        // 檢查信箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadCredentialsException("信箱已存在");
        }

        // 創建新使用者
        User user = User.builder()
                .studentId(request.getStudentId())
                .username(request.getRealName()) // 使用 realName 作為 username
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.USER)
                .grade(request.getGrade())
                .build();

        User savedUser = userRepository.save(user);

        log.info("User registered successfully: {}", savedUser.getStudentId());

        return RegisterResponse.builder()
                .message("註冊成功")
                .studentId(savedUser.getStudentId())
                .email(savedUser.getEmail())
                .realName(savedUser.getUsername()) // 現在 username 就是姓名
                .build();
    }

    @Override
    public UserInfoResponse getUserInfo(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 從 token 中獲取學號
        String studentId = jwtTokenUtil.getUsernameFromToken(token);
        
        // 使用學號查詢使用者
        User user = userRepository.findByStudentId(studentId)
                .orElseThrow(() -> new BadCredentialsException("使用者不存在"));

        // 回傳完整的使用者資訊（對應前端 user-profile.html 顯示欄位）
        return new UserInfoResponse(user);
    }

    @Override
    public void updatePassword(String token, UpdatePasswordRequest request) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 從 token 中獲取學號
        String studentId = jwtTokenUtil.getUsernameFromToken(token);
        
        // 使用學號查詢使用者
        User user = userRepository.findByStudentId(studentId)
                .orElseThrow(() -> new BadCredentialsException("使用者不存在"));

        // 驗證舊密碼
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadCredentialsException("舊密碼錯誤");
        }

        // 更新密碼
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password updated successfully for user: {}", user.getStudentId());
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        log.info("Forgot password request for studentId: {}", request.getStudentId());
        
        // 查詢使用者（使用學號）
        User user = userRepository.findByStudentId(request.getStudentId())
                .orElseThrow(() -> new BadCredentialsException("學號或信箱不存在"));

        // 驗證信箱
        if (!user.getEmail().equals(request.getEmail())) {
            throw new BadCredentialsException("學號與信箱不符");
        }

        // 刪除該使用者的舊 token
        passwordResetTokenRepository.deleteByUser(user);

        // 生成重置 token
        String resetToken = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(24);

        // 儲存重置 token
        PasswordResetToken passwordResetToken = new PasswordResetToken(resetToken, user, expiryDate);

        passwordResetTokenRepository.save(passwordResetToken);

        // 這裡應該發送重置密碼信件，暫時使用日誌記錄
        log.info("Password reset token generated for user: {}, token: {}, expiry: {}", 
                user.getUsername(), resetToken, expiryDate);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        // 驗證重置 token
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getResetToken())
                .orElseThrow(() -> new BadCredentialsException("無效的重置連結"));

        // 檢查 token 是否過期
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            passwordResetTokenRepository.delete(resetToken);
            throw new BadCredentialsException("重置連結已過期");
        }

        // 檢查 token 是否已使用
        if (resetToken.isUsed()) {
            throw new BadCredentialsException("重置連結已被使用");
        }

        User user = resetToken.getUser();

        // 更新密碼
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // 標記 token 為已使用
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("Password reset successful for user: {}", user.getUsername());
    }

    @Override
    public Boolean validateResetToken(String token) {
        try {
            PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                    .orElseThrow(() -> new BadCredentialsException("無效的重置連結"));

            // 檢查 token 是否過期
            if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
                passwordResetTokenRepository.delete(resetToken);
                return false;
            }

            // 檢查 token 是否已使用
            if (resetToken.isUsed()) {
                return false;
            }

            User user = resetToken.getUser();
            log.info("Reset token validation successful for user: {}", user.getUsername());
            return true;

        } catch (Exception e) {
            log.warn("Reset token validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void logout(String token) {
        // 實現登出邏輯
        log.info("User logout");
    }

    @Override
    public Boolean validateToken(String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            return jwtTokenUtil.validateToken(token);
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    // 開發用：測試密碼驗證用，便於定位登入 400 的真因
    @Override
    public org.springframework.http.ResponseEntity<String> testPasswordValidation(String studentId, String password) {
        try {
            log.info("測試密碼驗證 - studentId: {}, password: {}", studentId, password);
            
            var userOpt = userRepository.findByStudentId(studentId);
            if (userOpt.isEmpty()) {
                log.warn("用戶不存在: {}", studentId);
                return org.springframework.http.ResponseEntity.ok("❌ 用戶不存在: " + studentId);
            }

            var user = userOpt.get();
            log.info("找到用戶 - ID: {}, username: {}, studentId: {}", user.getId(), user.getUsername(), user.getStudentId());
            
            String storedHash = user.getPassword();
            log.info("資料庫密碼 hash: {}", storedHash);
            
            boolean matches = passwordEncoder.matches(password, storedHash);
            log.info("密碼匹配結果: {}", matches);
            
            String suggestedHash = passwordEncoder.encode(password);
            log.info("建議的新 hash: {}", suggestedHash);

            StringBuilder result = new StringBuilder();
            result.append("=== 密碼驗證測試結果 ===\n\n");
            result.append("用戶資訊:\n");
            result.append("  學號: ").append(user.getStudentId()).append("\n");
            result.append("  姓名: ").append(user.getUsername()).append("\n");
            result.append("  角色: ").append(user.getRole()).append("\n\n");
            
            result.append("密碼資訊:\n");
            result.append("  輸入密碼: ").append(password).append(" (長度: ").append(password.length()).append(")\n");
            result.append("  資料庫 hash: ").append(storedHash.substring(0, Math.min(30, storedHash.length()))).append("...\n");
            result.append("  Hash 長度: ").append(storedHash.length()).append("\n\n");
            
            result.append("驗證結果: ").append(matches ? "✅ 密碼正確" : "❌ 密碼錯誤").append("\n\n");
            
            if (!matches) {
                result.append("建議操作:\n");
                result.append("執行以下 SQL 更新密碼:\n\n");
                result.append("UPDATE users SET password = N'").append(suggestedHash).append("' WHERE student_id = N'").append(studentId).append("';\n");
            }

            return org.springframework.http.ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            log.error("測試密碼驗證失敗", e);
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                .body("測試失敗: " + e.getClass().getName() + " - " + e.getMessage() + "\n堆疊: " + java.util.Arrays.toString(e.getStackTrace()));
        }
    }
}

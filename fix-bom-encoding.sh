#!/bin/bash

echo "=== 修復 AuthServiceImpl.java BOM 編碼問題 ==="

# 設定檔案路徑
TARGET_FILE="/home/azureuser/lhu-backend/src/main/java/com/example/lhubackend/service/impl/AuthServiceImpl.java"

echo "1. 備份原檔案..."
if [ -f "$TARGET_FILE" ]; then
    cp "$TARGET_FILE" "${TARGET_FILE}.backup.$(date +%Y%m%d_%H%M%S)"
    echo "已備份到: ${TARGET_FILE}.backup.$(date +%Y%m%d_%H%M%S)"
fi

echo "2. 移除 BOM 並重新創建檔案..."
cat > "$TARGET_FILE" << 'EOF'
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
        
        // 驗證驗證碼
        if (!captchaService.verifyCaptcha(request.getCaptchaUuid(), request.getCaptchaCode())) {
            throw new BadCredentialsException("驗證碼錯誤或已過期");
        }
        
        // 查詢使用者（使用學號）
        User user = userRepository.findByStudentId(request.getStudentId())
                .orElseThrow(() -> new BadCredentialsException("學號或密碼錯誤"));

        // 驗證密碼
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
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

        return new UserInfoResponse(
                user.getId(),
                user.getUsername(), // 顯示姓名
                user.getEmail(),
                user.getRole().name(),
                user.getStudentId()
        );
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

        // 儲存重置 token (使用 new 而不是 builder)
        PasswordResetToken passwordResetToken = new PasswordResetToken();
        passwordResetToken.setToken(resetToken);
        passwordResetToken.setUser(user);
        passwordResetToken.setExpiryDate(expiryDate);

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
}
EOF

echo "3. 檢查檔案內容..."
echo "檔案前3行:"
head -3 "$TARGET_FILE"

echo ""
echo "4. 檢查 BOM..."
if [ "$(head -c 3 "$TARGET_FILE" | xxd -p)" = "efbbbf" ]; then
    echo "❌ 檔案仍有 BOM，正在移除..."
    # 移除 BOM
    sed -i '1s/\xEF\xBB\xBF//' "$TARGET_FILE"
else
    echo "✅ 檔案沒有 BOM"
fi

echo ""
echo "5. 測試編譯..."
cd /home/azureuser/lhu-backend
gradle compileJava --console=plain

if [ $? -eq 0 ]; then
    echo "✅ 編譯成功！"
    echo ""
    echo "6. 開始完整編譯..."
    gradle bootJar --console=plain
    
    if [ $? -eq 0 ]; then
        echo "✅ JAR 建置成功！"
        echo "檔案位置: build/libs/"
        ls -la build/libs/*.jar
    else
        echo "❌ JAR 建置失敗"
    fi
else
    echo "❌ 編譯失敗"
fi

echo ""
echo "=== 修復完成 ==="

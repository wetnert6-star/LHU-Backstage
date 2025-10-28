package com.example.lhubackend.controller;

import com.example.lhubackend.dto.request.ForgotPasswordRequest;
import com.example.lhubackend.dto.request.LoginRequest;
import com.example.lhubackend.dto.request.ResetPasswordRequest;
import com.example.lhubackend.dto.request.UpdatePasswordRequest;
import com.example.lhubackend.dto.RegisterRequest;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.CaptchaResponse;
import com.example.lhubackend.dto.response.LoginResponse;
import com.example.lhubackend.dto.response.RegisterResponse;
import com.example.lhubackend.dto.response.UserInfoResponse;
import com.example.lhubackend.service.AuthService;
import com.example.lhubackend.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "認證管理", description = "用戶認證、註冊、登入相關API")
@CrossOrigin(originPatterns = {"*"}, allowedHeaders = "*", allowCredentials = "true")
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;

    /**
     * 生成登入驗證碼
     */
    @GetMapping("/captcha")
    @Operation(summary = "生成驗證碼", description = "生成圖形驗證碼，用於登入時的人機驗證")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "驗證碼生成成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "驗證碼生成失敗")
    })
    public ResponseEntity<ApiResponse<CaptchaResponse>> generateCaptcha() {
        try {
            CaptchaResponse captcha = captchaService.generateCaptcha();
            return ResponseEntity.ok(ApiResponse.success("驗證碼生成成功", captcha));
        } catch (Exception e) {
            log.error("Failed to generate captcha", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("驗證碼生成失敗"));
        }
    }

    @PostMapping("/login")
    @Operation(
        summary = "用戶登入", 
        description = "用戶登入系統。\n\n" +
            "**使用步驟：**\n" +
            "1. 先調用 `/api/auth/captcha` 獲取驗證碼\n" +
            "2. 填寫 studentId (學號)、password (密碼)、captchaCode (驗證碼文字) 和 captchaUuid (驗證碼ID)\n\n" +
            "**測試模式：**\n" +
            "- 可以使用 captchaCode='test' 和 captchaUuid='test' 來跳過驗證碼驗證\n" +
            "- 或使用 `/api/auth/admin-login` 端點進行無驗證碼登入"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "登入成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "登入失敗：密碼錯誤或驗證碼錯誤")
    })
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(ApiResponse.success("登入成功", response));
        } catch (Exception e) {
            log.error("Login failed for user: {}", request.getStudentId(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 使用者註冊
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            RegisterResponse response = authService.register(request);
            return ResponseEntity.ok(ApiResponse.success("註冊成功", response));
        } catch (IllegalArgumentException e) {
            log.error("Registration failed - validation error", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Registration failed for student: {}", request.getStudentId(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("註冊失敗，請檢查輸入資料"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                authService.logout(token);
                return ResponseEntity.ok(ApiResponse.success("登出成功", null));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的授權標頭"));
        } catch (Exception e) {
            log.error("Logout failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("登出失敗"));
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                Boolean isValid = authService.validateToken(token);
                return ResponseEntity.ok(ApiResponse.success("Token 驗證完成", isValid));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的授權標頭"));
        } catch (Exception e) {
            log.error("Token validation failed", e);
            return ResponseEntity.ok(ApiResponse.success("Token 驗證完成", false));
        }
    }
    
    @PutMapping("/updatePassword")
    public ResponseEntity<ApiResponse<String>> updatePassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdatePasswordRequest request) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                authService.updatePassword(token, request);
                return ResponseEntity.ok(ApiResponse.success("密碼更新成功", "密碼已成功更新"));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的授權標頭"));
        } catch (IllegalArgumentException e) {
            log.error("Password update failed - validation error", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Password update failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("密碼更新失敗"));
        }
    }
    
    @GetMapping("/userInfo")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                UserInfoResponse userInfo = authService.getUserInfo(token);
                return ResponseEntity.ok(ApiResponse.success("使用者資訊獲取成功", userInfo));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的授權標頭"));
        } catch (Exception e) {
            log.error("Get user info failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("獲取使用者資訊失敗"));
        }
    }
    
    @PostMapping("/forgotPassword")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        try {
            authService.forgotPassword(request);
            return ResponseEntity.ok(ApiResponse.success("密碼重置郵件已發送", 
                    "如果提供的使用者名稱和電子郵件正確，您將收到重置密碼的指示"));
        } catch (IllegalStateException e) {
            log.error("Forgot password failed - rate limit", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Forgot password failed for user: {}", request.getStudentId(), e);
            // 安全考量：不透露具體的錯誤信息
            return ResponseEntity.ok(ApiResponse.success("密碼重置郵件已發送", 
                    "如果提供的使用者名稱和電子郵件正確，您將收到重置密碼的指示"));
        }
    }
    
    @PostMapping("/resetPassword")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            authService.resetPassword(request);
            return ResponseEntity.ok(ApiResponse.success("密碼重置成功", "您的密碼已成功重置，請使用新密碼登入"));
        } catch (IllegalArgumentException e) {
            log.error("Reset password failed - validation error", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Reset password failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("密碼重置失敗，請檢查重置token是否有效"));
        }
    }

    @GetMapping("/validateResetToken")
    public ResponseEntity<ApiResponse<Boolean>> validateResetToken(@RequestParam String token) {
        try {
            Boolean isValid = authService.validateResetToken(token);
            return ResponseEntity.ok(ApiResponse.success("Token 驗證完成", isValid));
        } catch (Exception e) {
            log.error("Reset token validation failed", e);
            return ResponseEntity.ok(ApiResponse.success("Token 驗證完成", false));
        }
    }

    // 測試用管理員登錄端點（無驗證碼）
    @PostMapping("/admin-login")
    @Operation(
        summary = "簡易登入（測試用）", 
        description = "無需驗證碼的登入端點，適用於 Swagger UI 測試。\n\n" +
            "**使用方法：**\n" +
            "- 僅需提供 username (學號) 和 password (密碼)\n" +
            "- 不需要驗證碼\n\n" +
            "**測試帳號：**\n" +
            "- admin / admin123\n" +
            "- user / user123"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "登入成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "登入失敗")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> adminLogin(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            
            if (username == null || password == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("請提供 username 和 password"));
            }
            
            // 創建登錄請求對象
            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setStudentId(username);
            loginRequest.setPassword(password);
            loginRequest.setCaptchaCode("test"); // 跳過驗證碼
            loginRequest.setCaptchaUuid("test");
            
            LoginResponse result = authService.login(loginRequest);
            Map<String, Object> responseData = Map.of(
                "token", result.getToken(),
                "userInfo", result.getUserInfo()
            );
            return ResponseEntity.ok(ApiResponse.success("登入成功", responseData));
        } catch (Exception e) {
            log.error("Simple login failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("登入失敗: " + e.getMessage()));
        }
    }
    
    /**
     * 測試密碼驗證（僅開發用）
     */
    @GetMapping("/test-password-debug")
    @Operation(summary = "測試密碼驗證", description = "開發用測試端點，不需要認證")
    public ResponseEntity<String> testPasswordDebug(
            @RequestParam String studentId,
            @RequestParam String password) {
        return authService.testPasswordValidation(studentId, password);
    }
    
    /**
     * BCrypt 工具（僅開發用）- 生成和驗證
     */
    @GetMapping("/bcrypt-tool")
    @Operation(summary = "BCrypt工具", description = "生成hash或驗證密碼")
    public ResponseEntity<String> bcryptTool(
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String hash,
            @RequestParam(required = false, defaultValue = "generate") String mode) {
        try {
            org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = 
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
            
            StringBuilder result = new StringBuilder();
            
            if ("generate".equals(mode) && password != null) {
                String newHash = encoder.encode(password);
                result.append("Password: ").append(password).append("\n");
                result.append("BCrypt Hash: ").append(newHash).append("\n\n");
                result.append("SQL for admin:\n");
                result.append("UPDATE users SET password = N'").append(newHash).append("' WHERE student_id = N'admin';\n\n");
                result.append("SQL for user:\n");
                result.append("UPDATE users SET password = N'").append(newHash).append("' WHERE student_id = N'user';\n\n");
                result.append("SQL for student:\n");
                result.append("UPDATE users SET password = N'").append(newHash).append("' WHERE student_id = N'student';\n");
            } else if ("verify".equals(mode) && password != null && hash != null) {
                boolean matches = encoder.matches(password, hash);
                result.append("Password: ").append(password).append("\n");
                result.append("Hash: ").append(hash).append("\n");
                result.append("Matches: ").append(matches ? "YES" : "NO").append("\n");
            } else {
                result.append("Usage:\n");
                result.append("Generate: ?mode=generate&password=admin123\n");
                result.append("Verify: ?mode=verify&password=admin123&hash=HASH_HERE\n");
            }
            
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            return ResponseEntity.ok("Error: " + e.getMessage());
        }
    }
}

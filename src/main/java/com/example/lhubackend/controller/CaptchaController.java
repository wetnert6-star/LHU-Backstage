package com.example.lhubackend.controller;

import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.CaptchaResponse;
import com.example.lhubackend.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/captcha")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = {"*"}, allowedHeaders = "*", allowCredentials = "true")
@Tag(name = "驗證碼管理", description = "驗證碼生成和驗證相關 API")
public class CaptchaController {
    
    private final CaptchaService captchaService;
    
    /**
     * 生成驗證碼
     */
    @Operation(summary = "生成驗證碼", description = "生成圖形驗證碼，用於使用者認證")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "驗證碼生成成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "驗證碼生成失敗")
    })
    @GetMapping("/generate")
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
    
    /**
     * 驗證驗證碼（可選的獨立驗證端點）
     */
    @Operation(summary = "驗證驗證碼", description = "驗證使用者輸入的驗證碼是否正確")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "驗證完成")
    })
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Boolean>> verifyCaptcha(
            @Parameter(description = "驗證碼唯一識別碼", required = true, example = "uuid-123")
            @RequestParam String uuid,
            @Parameter(description = "使用者輸入的驗證碼", required = true, example = "ABCD")
            @RequestParam String code) {
        try {
            boolean isValid = captchaService.verifyCaptcha(uuid, code);
            return ResponseEntity.ok(ApiResponse.success("驗證完成", isValid));
        } catch (Exception e) {
            log.error("Captcha verification failed", e);
            return ResponseEntity.ok(ApiResponse.success("驗證完成", false));
        }
    }
}

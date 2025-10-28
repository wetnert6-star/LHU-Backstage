package com.example.lhubackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "登入請求")
public class LoginRequest {
    
    @NotBlank(message = "學號不能為空")
    @Schema(description = "學號", example = "admin", required = true)
    private String studentId;
    
    @NotBlank(message = "密碼不能為空")
    @Schema(description = "密碼", example = "admin123", required = true)
    private String password;
    
    @NotBlank(message = "驗證碼不能為空")
    @Schema(description = "驗證碼（測試模式可用 'test'）", example = "test", required = true)
    private String captchaCode;
    
    @NotBlank(message = "驗證碼ID不能為空")
    @Schema(description = "驗證碼UUID（測試模式可用 'test'）", example = "test", required = true)
    private String captchaUuid;
}

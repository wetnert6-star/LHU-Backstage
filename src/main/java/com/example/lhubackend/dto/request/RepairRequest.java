package com.example.lhubackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "設備報修請求")
public class RepairRequest {
    
    @NotBlank(message = "報修類別不能為空")
    @Size(max = 100, message = "報修類別長度不能超過100個字符")
    @Schema(description = "報修類別", example = "電腦設備", required = true)
    private String category;
    
    @NotBlank(message = "報修地點不能為空")
    @Size(max = 200, message = "報修地點長度不能超過200個字符")
    @Schema(description = "報修地點", example = "資訊中心301室", required = true)
    private String location;
    
    @NotBlank(message = "問題描述不能為空")
    @Size(max = 2000, message = "問題描述長度不能超過2000個字符")
    @Schema(description = "問題描述", example = "電腦無法開機，按下電源鍵沒有反應", required = true)
    private String description;
    
    @NotBlank(message = "聯絡方式不能為空")
    @Size(max = 200, message = "聯絡方式長度不能超過200個字符")
    @Schema(description = "聯絡方式", example = "張三, 分機1234, email@example.com", required = true)
    private String contactInfo;
    
    @Schema(description = "圖片文件路徑陣列", example = "[\"uploads/uuid1.jpg\", \"uploads/uuid2.png\"]")
    private List<String> images;
    
    @NotNull(message = "時間戳記不能為空")
    @Schema(description = "報修時間（ISO格式）", example = "2025-08-04T10:30:00", required = true)
    private LocalDateTime timestamp;
}

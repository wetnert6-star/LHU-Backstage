package com.example.lhubackend.dto.response;

import com.example.lhubackend.config.FileUploadConfig;
import com.example.lhubackend.entity.Repair;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "設備報修回應")
public class RepairResponse {
    
    @Schema(description = "報修單ID", example = "12345")
    private Long repairId;
    
    @Schema(description = "報修類別", example = "電腦設備")
    private String category;
    
    @Schema(description = "報修地點", example = "資訊中心301室")
    private String location;
    
    @Schema(description = "問題描述", example = "電腦無法開機，按下電源鍵沒有反應")
    private String description;
    
    @Schema(description = "聯絡方式", example = "張三, 分機1234, email@example.com")
    private String contactInfo;
    
    @Schema(description = "圖片訪問URL陣列")
    private List<String> images;
    
    @Schema(description = "圖片文件路徑陣列（內部使用）")
    private List<String> imagePaths;
    
    @Schema(description = "報修時間", example = "2025-08-04T10:30:00")
    private LocalDateTime timestamp;
    
    @Schema(description = "處理狀態", example = "PENDING")
    private String status;
    
    @Schema(description = "狀態顯示名稱", example = "待處理")
    private String statusDisplayName;
    
    @Schema(description = "建立時間", example = "2025-08-04T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "更新時間", example = "2025-08-04T10:30:00")
    private LocalDateTime updatedAt;
    
    @Schema(description = "建立者使用者名稱", example = "D12345")
    private String createdBy;
    
    @Schema(description = "使用者資訊")
    private UserInfo user;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "使用者資訊")
    public static class UserInfo {
        @Schema(description = "使用者名稱", example = "D12345")
        private String username;
        
        @Schema(description = "學號", example = "D12345")
        private String studentId;
        
        @Schema(description = "真實姓名", example = "張三")
        private String realName;
        
        @Schema(description = "系所", example = "資訊工程系")
        private String department;
        
        @Schema(description = "年級", example = "大一")
        private String grade;
    }
    
    /**
     * 從 Repair 實體轉換為 RepairResponse
     */
    public static RepairResponse fromEntity(Repair repair) {
        return RepairResponse.builder()
                .repairId(repair.getRepairId())
                .category(repair.getCategory())
                .location(repair.getLocation())
                .description(repair.getDescription())
                .contactInfo(repair.getContactInfo())
                .imagePaths(repair.getImages()) // 存儲原始路徑
                .images(repair.getImages()) // 暫時用同樣的值，後續在 Service 層轉換為完整 URL
                .timestamp(repair.getTimestamp())
                .status(repair.getStatus().name())
                .statusDisplayName(repair.getStatus().getDisplayName())
                .createdAt(repair.getCreatedAt())
                .updatedAt(repair.getUpdatedAt())
                .createdBy(repair.getCreatedBy())
                .build();
    }
}

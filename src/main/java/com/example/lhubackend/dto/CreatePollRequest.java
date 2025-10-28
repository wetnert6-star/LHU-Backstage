package com.example.lhubackend.dto;

import com.example.lhubackend.entity.Poll;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.example.lhubackend.json.FlexibleLocalDateTimeDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 創建投票請求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "創建投票請求")
public class CreatePollRequest {

    @NotBlank(message = "投票標題不能為空")
    @Size(max = 200, message = "投票標題長度不能超過200字元")
    @Schema(description = "投票標題", example = "學生會長選舉")
    private String title;

    @Size(max = 1000, message = "投票描述長度不能超過1000字元")
    @Schema(description = "投票描述", example = "選出新一屆學生會長")
    private String description;

    @NotNull(message = "投票類型不能為空")
    @Schema(description = "投票類型", example = "STUDENT_PRESIDENT")
    private Poll.PollType type;

    @Schema(description = "開始時間", example = "2025-02-15T09:00:00Z")
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime startDate;

    @Schema(description = "結束時間", example = "2025-02-19T17:00:00Z")
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime endDate;

    // 兼容前端的 endTime 欄位
    @Schema(description = "結束時間 (前端兼容)", example = "2025-02-19T17:00:00.000Z")
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime endTime;

    @Min(value = 1, message = "最大參與人數必須大於0")
    @Schema(description = "最大參與人數", example = "1250")
    private Integer maxParticipants;

    @Schema(description = "是否允許多重投票", example = "false")
    @Builder.Default
    private Boolean allowMultipleVotes = false;

    @Schema(description = "是否需要登入", example = "true")
    @Builder.Default
    private Boolean requireLogin = true;

    @NotEmpty(message = "投票選項不能為空")
    @Size(min = 2, message = "至少需要2個投票選項")
    @Valid
    @Schema(description = "投票選項列表")
    private List<PollOptionRequest> options;

    /**
     * 投票選項請求 DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "投票選項")
    public static class PollOptionRequest {

        @Size(max = 200, message = "選項文字長度不能超過200字元")
        @Schema(description = "選項文字", example = "候選人A - 張小明")
        private String optionText;

        @Size(max = 500, message = "選項描述長度不能超過500字元")
        @Schema(description = "選項描述", example = "資訊系三年級，學生會幹部經驗豐富")
        private String optionDescription;

        // 兼容前端的 title 和 description 欄位
        @Size(max = 200, message = "選項標題長度不能超過200字元")
        @Schema(description = "選項標題 (前端兼容)", example = "候選人A")
        private String title;

        @Size(max = 500, message = "選項描述長度不能超過500字元")
        @Schema(description = "選項描述 (前端兼容)", example = "資訊系三年級")
        private String description;

        @Min(value = 1, message = "顯示順序必須大於0")
        @Schema(description = "顯示順序", example = "1")
        @Builder.Default
        private Integer displayOrder = 1;

        @Schema(description = "圖片URL", example = "https://example.com/image.jpg")
        private String imageUrl;

        // 獲取實際的選項文字 (兼容前端)
        public String getActualOptionText() {
            if (title != null && !title.trim().isEmpty()) {
                return title.trim();
            }
            if (optionText != null && !optionText.trim().isEmpty()) {
                return optionText.trim();
            }
            return null;
        }

        // 獲取實際的選項描述 (兼容前端)
        public String getActualOptionDescription() {
            if (description != null && !description.trim().isEmpty()) {
                return description.trim();
            }
            if (optionDescription != null && !optionDescription.trim().isEmpty()) {
                return optionDescription.trim();
            }
            return null;
        }

        // 驗證是否有有效的選項文字
        public boolean hasValidOptionText() {
            return getActualOptionText() != null;
        }
    }

    /**
     * 驗證結束時間是否在開始時間之後
     */
    @AssertTrue(message = "結束時間必須在開始時間之後")
    public boolean isEndDateAfterStartDate() {
        LocalDateTime actualStartDate = startDate != null ? startDate : LocalDateTime.now();
        LocalDateTime actualEndDate = endTime != null ? endTime : endDate;
        
        if (actualEndDate == null) {
            return false; // 結束時間必須存在
        }
        
        return actualEndDate.isAfter(actualStartDate);
    }

    /**
     * 驗證是否有有效的結束時間
     */
    @AssertTrue(message = "必須提供結束時間")
    public boolean hasValidEndTime() {
        return endTime != null || endDate != null;
    }

    /**
     * 驗證投票選項是否有效
     */
    @AssertTrue(message = "所有投票選項必須有標題")
    public boolean hasValidOptions() {
        if (options == null || options.isEmpty()) {
            return false;
        }
        return options.stream().allMatch(option -> option.hasValidOptionText());
    }
}

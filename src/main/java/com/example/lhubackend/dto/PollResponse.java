package com.example.lhubackend.dto;

import com.example.lhubackend.entity.Poll;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投票回應 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "投票回應")
public class PollResponse {

    @Schema(description = "投票ID", example = "1")
    private Long pollId;

    @Schema(description = "投票標題", example = "學生會長選舉")
    private String title;

    @Schema(description = "投票描述", example = "選出新一屆學生會長")
    private String description;

    @Schema(description = "投票類型", example = "STUDENT_PRESIDENT")
    private Poll.PollType type;

    @Schema(description = "投票類型顯示名稱", example = "學生會長選舉")
    private String typeDisplayName;

    @Schema(description = "投票狀態", example = "ACTIVE")
    private Poll.PollStatus status;

    @Schema(description = "投票狀態顯示名稱", example = "進行中")
    private String statusDisplayName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "開始時間", example = "2025-02-15 09:00:00")
    private LocalDateTime startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "結束時間", example = "2025-02-19 17:00:00")
    private LocalDateTime endDate;

    @Schema(description = "最大參與人數", example = "1250")
    private Integer maxParticipants;

    @Schema(description = "當前參與人數", example = "890")
    private Integer currentParticipants;

    @Schema(description = "參與進度百分比", example = "71.2")
    private Double progressPercentage;

    @Schema(description = "是否允許多重投票", example = "false")
    private Boolean allowMultipleVotes;

    @Schema(description = "是否需要登入", example = "true")
    private Boolean requireLogin;

    @Schema(description = "創建者用戶名", example = "admin")
    private String creatorUsername;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "創建時間", example = "2025-02-10 14:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "投票選項列表")
    private List<PollOptionResponse> options;

    @Schema(description = "是否已投票", example = "false")
    private Boolean hasVoted;

    @Schema(description = "用戶投票的選項ID", example = "3")
    private Long userVotedOptionId;

    @Schema(description = "總投票數", example = "890")
    private Integer totalVotes;

    @Schema(description = "是否進行中", example = "true")
    private Boolean isActive;

    /**
     * 投票選項回應 DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "投票選項回應")
    public static class PollOptionResponse {

        @Schema(description = "選項ID", example = "1")
        private Long optionId;

        @Schema(description = "選項文字", example = "候選人A - 張小明")
        private String optionText;

        @Schema(description = "選項描述", example = "資訊系三年級，學生會幹部經驗豐富")
        private String optionDescription;

        @Schema(description = "顯示順序", example = "1")
        private Integer displayOrder;

        @Schema(description = "投票數", example = "285")
        private Integer voteCount;

        @Schema(description = "投票百分比", example = "32.0")
        private Double votePercentage;

        @Schema(description = "是否啟用", example = "true")
        private Boolean isActive;

        @Schema(description = "圖片URL", example = "https://example.com/image.jpg")
        private String imageUrl;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @Schema(description = "創建時間", example = "2025-02-10 14:30:00")
        private LocalDateTime createdAt;
    }
}

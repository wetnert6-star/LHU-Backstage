package com.example.lhubackend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 投票請求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "投票請求")
public class VoteRequest {

    @NotNull(message = "投票ID不能為空")
    @Schema(description = "投票ID", example = "1")
    private Long pollId;

    @NotNull(message = "選項ID不能為空")
    @Schema(description = "選項ID", example = "3")
    private Long optionId;

    @Schema(description = "是否匿名投票", example = "false")
    @Builder.Default
    private Boolean isAnonymous = false;
}

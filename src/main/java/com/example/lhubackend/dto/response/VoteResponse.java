package com.example.lhubackend.dto.response;

import com.example.lhubackend.entity.Poll;
import com.example.lhubackend.entity.Vote;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 投票記錄回應 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteResponse {
    
    private Long voteId;
    private Long pollId;
    private Long optionId;
    private Long userId;
    private LocalDateTime createdAt;
    
    // 投票相關資訊
    private PollInfo poll;
    private OptionInfo selectedOption;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PollInfo {
        private Long pollId;
        private String title;
        private String description;
        private Poll.PollType type;
        private String typeDisplayName;
        private Poll.PollStatus status;
        private String statusDisplayName;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionInfo {
        private Long optionId;
        private String optionText;
        private String optionDescription;
    }
    
    /**
     * 從 Vote entity 轉換為 VoteResponse
     */
    public static VoteResponse fromEntity(Vote vote) {
        VoteResponseBuilder builder = VoteResponse.builder()
                .voteId(vote.getVoteId())
                .pollId(vote.getPollId())
                .optionId(vote.getOptionId())
                .userId(vote.getUserId())
                .createdAt(vote.getCreatedAt());
        
        // 如果 poll 已載入,添加 poll 資訊
        if (vote.getPoll() != null) {
            Poll poll = vote.getPoll();
            builder.poll(PollInfo.builder()
                    .pollId(poll.getPollId())
                    .title(poll.getTitle())
                    .description(poll.getDescription())
                    .type(poll.getType())
                    .typeDisplayName(poll.getType().getDisplayName())
                    .status(poll.getStatus())
                    .statusDisplayName(poll.getStatus().getDisplayName())
                    .startDate(poll.getStartDate())
                    .endDate(poll.getEndDate())
                    .build());
        }
        
        // 如果 pollOption 已載入,添加選項資訊
        if (vote.getPollOption() != null) {
            builder.selectedOption(OptionInfo.builder()
                    .optionId(vote.getPollOption().getOptionId())
                    .optionText(vote.getPollOption().getOptionText())
                    .optionDescription(vote.getPollOption().getOptionDescription())
                    .build());
        }
        
        return builder.build();
    }
}

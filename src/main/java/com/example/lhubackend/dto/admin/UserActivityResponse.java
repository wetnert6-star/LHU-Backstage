package com.example.lhubackend.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityResponse {

    private BasicUserInfo user;

    private Stats stats;

    private List<PostSummary> posts;
    private List<ReplySummary> replies;
    private List<LikeSummary> likes;
    private List<VoteSummary> votes;
    private List<RepairSummary> repairs;
    private List<MarketItemSummary> marketItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicUserInfo {
        private Long id;
        private String username;
        private String email;
        private String role;
        private String studentId;
        private String department;
        private String grade;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Stats {
        private long postCount;
        private long replyCount;
        private long likeCount;
        private long voteCount;
        private long repairCount;
        private long marketItemCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PostSummary {
        private Long postId;
        private String content;
        private LocalDateTime createTime;
        private Long likeCount;
        private Long replyCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReplySummary {
        private Long replyId;
        private Long postId;
        private String content;
        private LocalDateTime createTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LikeSummary {
        private Long postId;
        private LocalDateTime createTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoteSummary {
        private Long voteId;
        private Long pollId;
        private Long optionId;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepairSummary {
        private Long repairId;
        private String category;
        private String location;
        private String status;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MarketItemSummary {
        private Long itemId;
        private String itemName;
        private BigDecimal itemPrice;
        private Byte itemStatus;
        private Byte itemCategory;
        private LocalDateTime createTime;
    }
}

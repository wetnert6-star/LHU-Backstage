package com.example.lhubackend.ticket.dto;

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
public class TicketItemDetailsResponse {
    private Long itemId;
    private String name;
    private Integer amount;
    private Boolean restrictStore;
    private Long storeUserId;
    private LocalDateTime expiryDate;

    private Integer totalIssued;     // 累計發行
    private Integer totalRedeemed;   // 累計兌換
    private Integer totalRedeemable; // 目前可兌換

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IssueBrief {
        private Long issueId;
        private Integer redeemableCount;
        private Integer redeemedCount;
        private LocalDateTime createdAt;
    }

    private List<IssueBrief> issues;
}

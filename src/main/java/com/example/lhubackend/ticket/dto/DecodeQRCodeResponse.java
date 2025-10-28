package com.example.lhubackend.ticket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecodeQRCodeResponse {
    private List<TicketInfo> tickets;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketInfo {
        private Long recipientId;
        private Long serialId;
        private String serialNumber;
        private String itemName;
        private Integer amount;
        private String expiry;
        private Long ownerUserId;
        private String ownerName;
        private boolean redeemable;
        private String status; // REDEEMABLE / REDEEMED / EXPIRED / INVALID
    }
}

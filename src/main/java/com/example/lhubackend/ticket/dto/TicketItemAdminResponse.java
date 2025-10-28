package com.example.lhubackend.ticket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketItemAdminResponse {
    private Long itemId;
    private String name;
    private Integer amount;
    private Boolean restrictStore;
    private Long storeUserId;
    private Integer totalIssued;
    private Integer totalRedeemed;
    private Integer totalRedeemable;
}

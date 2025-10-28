package com.example.lhubackend.ticket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketItemResponse {
    private Long itemId;
    private String name;
    private Integer amount;
    private Boolean restrictStore;
    private Long storeUserId;
    private String expiryDate;
}

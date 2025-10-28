package com.example.lhubackend.ticket.dto;

import lombok.Data;

@Data
public class TicketItemRequest {
    private Long itemId;
    private String name;
    private Integer amount; // 金額（整數金額）
    private Boolean restrictStore; // 是否限定店家兌換
    private Long storeUserId; // 限定店家時對應的 userId
    private String expiryDate; // yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss
}

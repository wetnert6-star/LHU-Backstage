package com.example.lhubackend.ticket.dto;

import lombok.Data;

@Data
public class ClaimTicketRequest {
    private Long itemId; // 目標品項（可選）
}

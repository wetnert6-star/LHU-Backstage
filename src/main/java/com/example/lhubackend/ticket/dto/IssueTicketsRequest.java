package com.example.lhubackend.ticket.dto;

import lombok.Data;

@Data
public class IssueTicketsRequest {
    private Long itemId;
    private Integer quantity;
    private String notes; // 可選，管理端備註
}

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
public class IssueTicketsResponse {
    private Long issueId;
    private Long itemId;
    private Integer requestedQuantity;
    private Integer createdQuantity;
    private List<Long> recipientIds; // 用於生成 QR 或查驗
    private List<String> serialNumbersPreview; // 前幾個序號預覽
}

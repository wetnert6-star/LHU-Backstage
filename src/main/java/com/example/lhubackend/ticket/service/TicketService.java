package com.example.lhubackend.ticket.service;

import com.example.lhubackend.ticket.dto.DecodeQRCodeResponse;

import java.awt.image.BufferedImage;
import java.util.List;

public interface TicketService {
    // 生成 QR Code 二進位圖片
    BufferedImage generateQrImage(List<Long> recipientIds, int size);

    // 生成 Base64 data URL
    String generateQrDataUrl(List<Long> recipientIds, int size);

    // 解析兌換資訊（前端已解碼字串）
    DecodeQRCodeResponse redeemInfo(String decodedText, Long storeUserId);

    // 兌換操作
    void redeem(List<Long> recipientIds, Long storeUserId, Long operatorUserId);

    // 發行票券（建立 Issue、Serial 與對應 Recipient）
    com.example.lhubackend.ticket.dto.IssueTicketsResponse issueTickets(Long itemId, int quantity, Long creatorUserId, String notes);

    // 取得品項詳情（含各批次統計）
    com.example.lhubackend.ticket.dto.TicketItemDetailsResponse getItemDetails(Long itemId);

    // 學生領取一張票券（從該品項未綁定的 recipient 中取一張綁到自己）
    com.example.lhubackend.ticket.dto.ClaimTicketResponse claimOne(Long itemId, Long userId, String username);
}

package com.example.lhubackend.ticket.service.impl;
import com.example.lhubackend.ticket.dto.DecodeQRCodeResponse;
import com.example.lhubackend.ticket.entity.TicketIssue;
import com.example.lhubackend.ticket.entity.TicketItem;
import com.example.lhubackend.ticket.entity.TicketRecipient;
import com.example.lhubackend.ticket.entity.TicketSerial;
import com.example.lhubackend.ticket.dto.TicketItemDetailsResponse;
import com.example.lhubackend.ticket.dto.ClaimTicketResponse;
import com.example.lhubackend.ticket.repository.*;
import com.example.lhubackend.ticket.service.TicketService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.*;

import javax.imageio.ImageIO;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRecipientRepository recipientRepo;
    private final TicketSerialRepository serialRepo;
    private final TicketIssueRepository issueRepo;
    private final TicketItemRepository itemRepo;

    @Override
    public BufferedImage generateQrImage(List<Long> recipientIds, int size) {
        String text = String.join(",", recipientIds.stream().map(String::valueOf).toList());
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size);
            return MatrixToImageWriter.toBufferedImage(matrix);
        } catch (WriterException e) {
            throw new RuntimeException("QR 生成失敗: " + e.getMessage(), e);
        }
    }

    @Override
    public String generateQrDataUrl(List<Long> recipientIds, int size) {
        try {
            BufferedImage img = generateQrImage(recipientIds, size);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
            return "data:image/png;base64," + base64;
        } catch (Exception e) {
            throw new RuntimeException("QR 生成失敗: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DecodeQRCodeResponse redeemInfo(String decodedText, Long storeUserId) {
        if (decodedText == null || decodedText.isBlank()) {
            throw new IllegalArgumentException("輸入格式錯誤: decodedText 為空");
        }
        List<Long> ids = new ArrayList<>();
        for (String p : decodedText.split(",")) {
            try { ids.add(Long.parseLong(p.trim())); } catch (Exception e) { throw new IllegalArgumentException("輸入格式錯誤: " + p); }
        }
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("輸入格式錯誤: 無有效ID");
        }

        List<DecodeQRCodeResponse.TicketInfo> items = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (Long recipientId : ids) {
            TicketRecipient rec = recipientRepo.findById(recipientId).orElseThrow(() -> new NoSuchElementException("找不到票券持有人:" + recipientId));
            TicketSerial serial = serialRepo.findById(rec.getSerialId()).orElseThrow(() -> new NoSuchElementException("找不到票券序號:" + rec.getSerialId()));
            TicketIssue issue = issueRepo.findById(serial.getIssueId()).orElseThrow(() -> new NoSuchElementException("找不到票券發行:" + serial.getIssueId()));
            TicketItem item = itemRepo.findById(issue.getItemId()).orElseThrow(() -> new NoSuchElementException("找不到票券品項:" + issue.getItemId()));

            boolean redeemable = serial.getStatus() == TicketSerial.Status.REDEEMABLE;
            if (!redeemable) {
                // 保持項目，但標記不可兌換
            }
            if (Boolean.TRUE.equals(item.getRestrictStore()) && storeUserId != null && !Objects.equals(item.getStoreUserId(), storeUserId)) {
                throw new IllegalStateException("店家不相符");
            }

            items.add(DecodeQRCodeResponse.TicketInfo.builder()
                    .recipientId(recipientId)
                    .serialId(serial.getSerialId())
                    .serialNumber(serial.getSerialNumber())
                    .itemName(item.getName())
                    .amount(item.getAmount())
                    .expiry(item.getExpiryDate() == null ? null : fmt.format(item.getExpiryDate()))
                    .ownerUserId(rec.getOwnerUserId())
                    .ownerName(rec.getOwnerName())
                    .redeemable(redeemable)
                    .status(serial.getStatus().name())
                    .build());
        }

        return DecodeQRCodeResponse.builder().tickets(items).build();
    }

    @Override
    @Transactional
    public void redeem(List<Long> recipientIds, Long storeUserId, Long operatorUserId) {
        if (recipientIds == null || recipientIds.isEmpty()) {
            throw new IllegalArgumentException("輸入格式錯誤: recipientIds");
        }
        for (Long recipientId : recipientIds) {
            TicketRecipient rec = recipientRepo.findById(recipientId).orElseThrow(() -> new NoSuchElementException("找不到票券持有人:" + recipientId));
            TicketSerial serial = serialRepo.findById(rec.getSerialId()).orElseThrow(() -> new NoSuchElementException("找不到票券序號:" + rec.getSerialId()));
            TicketIssue issue = issueRepo.findById(serial.getIssueId()).orElseThrow(() -> new NoSuchElementException("找不到票券發行:" + serial.getIssueId()));
            TicketItem item = itemRepo.findById(issue.getItemId()).orElseThrow(() -> new NoSuchElementException("找不到票券品項:" + issue.getItemId()));

            if (serial.getStatus() != TicketSerial.Status.REDEEMABLE) {
                throw new IllegalStateException("狀態不可兌換");
            }
            if (Boolean.TRUE.equals(item.getRestrictStore()) && storeUserId != null && !Objects.equals(item.getStoreUserId(), storeUserId)) {
                throw new IllegalStateException("店家不相符");
            }

            // 更新序號狀態
            serial.setStatus(TicketSerial.Status.REDEEMED);
            serial.setRedeemedAt(java.time.LocalDateTime.now());
            serial.setRedeemedBy(operatorUserId);
            serialRepo.save(serial);

            // 更新發行計數
            int redeemable = Optional.ofNullable(issue.getRedeemableCount()).orElse(0);
            int redeemed = Optional.ofNullable(issue.getRedeemedCount()).orElse(0);
            if (redeemable <= 0) {
                throw new IllegalStateException("可兌換數量不足");
            }
            issue.setRedeemableCount(redeemable - 1);
            issue.setRedeemedCount(redeemed + 1);
            issue.setUpdatedAt(java.time.LocalDateTime.now());
            issueRepo.save(issue);
        }
    }

    @Override
    @Transactional
    public com.example.lhubackend.ticket.dto.IssueTicketsResponse issueTickets(Long itemId, int quantity, Long creatorUserId, String notes) {
        if (itemId == null) throw new IllegalArgumentException("itemId 必填");
        if (quantity <= 0) throw new IllegalArgumentException("quantity 必須 > 0");

        // 確認品項存在
        TicketItem item = itemRepo.findById(itemId).orElseThrow(() -> new NoSuchElementException("找不到票券品項:" + itemId));

        // 建立發行批次
        TicketIssue issue = new TicketIssue();
        issue.setItemId(item.getItemId());
        issue.setRedeemableCount(quantity);
        issue.setRedeemedCount(0);
        issue.setCreatedAt(java.time.LocalDateTime.now());
        issue.setUpdatedAt(java.time.LocalDateTime.now());
        issue = issueRepo.save(issue);

        // 依數量建立序號與 recipient（先不綁定擁有者，待領取後再指定）
        java.util.List<Long> recipientIds = new java.util.ArrayList<>();
        java.util.List<String> serialPreview = new java.util.ArrayList<>();
        int previewLimit = 5;
        for (int i = 1; i <= quantity; i++) {
            TicketSerial serial = new TicketSerial();
            serial.setIssueId(issue.getIssueId());
            serial.setSerialNumber(String.format("%d-%05d", issue.getIssueId(), i));
            serial.setStatus(TicketSerial.Status.REDEEMABLE);
            serial = serialRepo.save(serial);

            // 建立未指定持有人（ownerUserId=null）
            TicketRecipient rec = new TicketRecipient();
            rec.setSerialId(serial.getSerialId());
            rec.setOwnerUserId(null);
            rec.setOwnerName(null);
            rec = recipientRepo.save(rec);
            recipientIds.add(rec.getRecipientId());

            if (i <= previewLimit) serialPreview.add(serial.getSerialNumber());
        }

        return com.example.lhubackend.ticket.dto.IssueTicketsResponse.builder()
                .issueId(issue.getIssueId())
                .itemId(itemId)
                .requestedQuantity(quantity)
                .createdQuantity(quantity)
                .recipientIds(recipientIds)
                .serialNumbersPreview(serialPreview)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public TicketItemDetailsResponse getItemDetails(Long itemId) {
        TicketItem item = itemRepo.findById(itemId).orElseThrow(() -> new NoSuchElementException("找不到票券品項:" + itemId));
        List<TicketIssue> issues = issueRepo.findByItemId(itemId);

        int totalIssued = 0;
        int totalRedeemed = 0;
        int totalRedeemable = 0;
        List<TicketItemDetailsResponse.IssueBrief> briefs = new ArrayList<>();
        for (TicketIssue is : issues) {
            int redeemable = Optional.ofNullable(is.getRedeemableCount()).orElse(0);
            int redeemed = Optional.ofNullable(is.getRedeemedCount()).orElse(0);
            totalIssued += redeemable + redeemed;
            totalRedeemed += redeemed;
            totalRedeemable += redeemable;
            briefs.add(TicketItemDetailsResponse.IssueBrief.builder()
                    .issueId(is.getIssueId())
                    .redeemableCount(redeemable)
                    .redeemedCount(redeemed)
                    .createdAt(is.getCreatedAt())
                    .build());
        }

        return TicketItemDetailsResponse.builder()
                .itemId(item.getItemId())
                .name(item.getName())
                .amount(item.getAmount())
                .restrictStore(item.getRestrictStore())
                .storeUserId(item.getStoreUserId())
                .expiryDate(item.getExpiryDate())
                .totalIssued(totalIssued)
                .totalRedeemed(totalRedeemed)
                .totalRedeemable(totalRedeemable)
                .issues(briefs)
                .build();
    }

    @Override
    @Transactional
    public ClaimTicketResponse claimOne(Long itemId, Long userId, String username) {
        if (userId == null) throw new IllegalArgumentException("未登入");
        if (itemId == null) throw new IllegalArgumentException("itemId 必填");

        // 找到該品項尚未指派的 recipient（按照 issue 順序與 serial 順序）
        List<TicketIssue> issues = issueRepo.findByItemId(itemId);
        issues.sort(Comparator.comparing(TicketIssue::getCreatedAt));
        for (TicketIssue issue : issues) {
            if (Optional.ofNullable(issue.getRedeemableCount()).orElse(0) <= 0) continue;
            List<TicketSerial> serials = serialRepo.findByIssueId(issue.getIssueId());
            serials.sort(Comparator.comparing(TicketSerial::getSerialId));
            for (TicketSerial serial : serials) {
                // 找到該 serial 的 recipient，且未綁 owner
                List<TicketRecipient> recs = recipientRepo.findBySerialIdIn(List.of(serial.getSerialId()));
                if (recs.isEmpty()) continue;
                TicketRecipient rec = recs.get(0);
                if (rec.getOwnerUserId() == null) {
                    rec.setOwnerUserId(userId);
                    rec.setOwnerName(username);
                    recipientRepo.save(rec);

                    // 不需修改 serial 狀態（仍為 REDEEMABLE）
                    return ClaimTicketResponse.builder()
                            .recipientId(rec.getRecipientId())
                            .serialId(serial.getSerialId())
                            .serialNumber(serial.getSerialNumber())
                            .build();
                }
            }
        }

        throw new IllegalStateException("目前無可領取的票券");
    }
}

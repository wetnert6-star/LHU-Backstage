package com.example.lhubackend.ticket.controller;

import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.ticket.dto.DecodeQRCodeResponse;
import com.example.lhubackend.ticket.dto.TicketItemRequest;
import com.example.lhubackend.ticket.dto.IssueTicketsRequest;
import com.example.lhubackend.ticket.dto.IssueTicketsResponse;
import com.example.lhubackend.ticket.dto.TicketItemDetailsResponse;
import com.example.lhubackend.ticket.dto.ClaimTicketRequest;
import com.example.lhubackend.ticket.dto.ClaimTicketResponse;
import com.example.lhubackend.ticket.entity.TicketRecipient;
import com.example.lhubackend.ticket.repository.TicketRecipientRepository;
import com.example.lhubackend.ticket.entity.TicketItem;
import com.example.lhubackend.ticket.repository.TicketItemRepository;
import com.example.lhubackend.util.JwtTokenUtil;
import com.example.lhubackend.ticket.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.util.NoSuchElementException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/ticket")
@RequiredArgsConstructor
@Tag(name = "票券管理", description = "票券 QR Code 生成與兌換")
public class TicketController {

    private final TicketService ticketService;
    private final TicketRecipientRepository ticketRecipientRepository;
    private final TicketItemRepository ticketItemRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private static final int DEFAULT_QR_SIZE = 256;

    @PostMapping("/generateQRCode")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "生成 QR Code", description = "輸入 recipientIds 產生 256x256 PNG")
    public ResponseEntity<byte[]> generateQRCode(@RequestBody GenerateQrRequest request) {
        try {
            if (request == null || request.getTicketRecipientIds() == null || request.getTicketRecipientIds().isEmpty()) {
                return ResponseEntity.badRequest().body(null);
            }
            List<Long> ids = request.getTicketRecipientIds().stream()
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            var image = ticketService.generateQrImage(ids, DEFAULT_QR_SIZE);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            byte[] bytes = baos.toByteArray();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("生成 QR 發生錯誤", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/redeemInfo")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "兌換前資訊查驗", description = "解析已解碼字串並回傳票券資訊")
    public ResponseEntity<ApiResponse<DecodeQRCodeResponse>> redeemInfo(@RequestBody RedeemInfoRequest request) {
        try {
            DecodeQRCodeResponse resp = ticketService.redeemInfo(request.getDecodedText(), request.getStoreUserId());
            return ResponseEntity.ok(ApiResponse.success("查詢成功", resp));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("兌換前查驗失敗", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("系統錯誤"));
        }
    }

    @PostMapping("/redeem")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "兌換操作", description = "更新序號狀態並調整發行計數")
    public ResponseEntity<ApiResponse<Void>> redeem(@RequestBody RedeemRequest request) {
        try {
            List<Long> ids = Arrays.stream(request.getDecodedText().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            ticketService.redeem(ids, request.getStoreUserId(), request.getOperatorUserId());
            return ResponseEntity.ok(ApiResponse.success("兌換成功"));
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("輸入格式錯誤"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("兌換失敗", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("系統錯誤"));
        }
    }

    // ========== 票券品項：建立與列表 ==========
    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "新增票券品項", description = "建立票券品項，管理端或學生端可用於每月換票券")
    public ResponseEntity<ApiResponse<TicketItem>> createItem(@RequestBody TicketItemRequest req, @RequestHeader(value="Authorization", required=false) String authHeader) {
        try {
            if (req == null || req.getName() == null || req.getName().isBlank()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("名稱必填"));
            }
            TicketItem item = new TicketItem();
            item.setName(req.getName());
            item.setAmount(req.getAmount());
            item.setRestrictStore(Boolean.TRUE.equals(req.getRestrictStore()));
            item.setStoreUserId(req.getStoreUserId());
            if (req.getExpiryDate() != null && !req.getExpiryDate().isBlank()) {
                // 支援 yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss
                String s = req.getExpiryDate().trim();
                try {
                    if (s.length() == 10) {
                        item.setExpiryDate(java.time.LocalDate.parse(s).atStartOfDay());
                    } else {
                        item.setExpiryDate(java.time.LocalDateTime.parse(s.replace(" ", "T")));
                    }
                } catch (Exception ignore) { }
            }
            TicketItem saved = ticketItemRepository.save(item);
            return ResponseEntity.ok(ApiResponse.success("建立成功", saved));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("建立失敗"));
        }
    }

    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "票券品項列表")
    public ResponseEntity<ApiResponse<List<TicketItem>>> listItems() {
        List<TicketItem> items = ticketItemRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @GetMapping("/items/{itemId}/details")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "票券品項詳情", description = "回傳品項資訊與發行批次統計")
    public ResponseEntity<ApiResponse<TicketItemDetailsResponse>> itemDetails(@PathVariable Long itemId) {
        try {
            TicketItemDetailsResponse details = ticketService.getItemDetails(itemId);
            return ResponseEntity.ok(ApiResponse.success(details));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("查詢詳情失敗", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("查詢失敗"));
        }
    }

    // ========== 票券發行：建立批次與序號 ==========
    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN')")
    @Operation(summary = "發行票券", description = "建立發行批次、序號與預設 recipient（未指定持有人）")
    public ResponseEntity<ApiResponse<IssueTicketsResponse>> issue(@RequestBody IssueTicketsRequest req,
                                                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (req == null || req.getItemId() == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("itemId 必填"));
            }
            int qty = (req.getQuantity() == null) ? 0 : req.getQuantity();
            if (qty <= 0) {
                return ResponseEntity.badRequest().body(ApiResponse.error("quantity 必須 > 0"));
            }

            Long creatorUserId = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try { creatorUserId = jwtTokenUtil.getUserIdFromToken(authHeader.substring(7)); } catch (Exception ignored) {}
            }

            IssueTicketsResponse resp = ticketService.issueTickets(req.getItemId(), qty, creatorUserId, req.getNotes());
            return ResponseEntity.ok(ApiResponse.success("發行成功", resp));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("發行票券失敗", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("發行失敗"));
        }
    }

    // ========== 學生領取 ==========
    @PostMapping("/claimOne")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "領取一張票券", description = "將尚未指派的 recipient 綁定到當前使用者")
    public ResponseEntity<ApiResponse<ClaimTicketResponse>> claimOne(@RequestBody ClaimTicketRequest req,
                                                                     @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (req == null || req.getItemId() == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("itemId 必填"));
            }
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("未授權"));
            }
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);
            String username = jwtTokenUtil.getUsernameFromToken(token);
            ClaimTicketResponse resp = ticketService.claimOne(req.getItemId(), userId, username);
            return ResponseEntity.ok(ApiResponse.success("領取成功", resp));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("領取失敗", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("領取失敗"));
        }
    }

    // ========== 查詢我的票券（持有人） ==========
    @GetMapping("/myTickets")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'TEACHER_STAFF', 'STUDENT')")
    @Operation(summary = "我的票券清單", description = "依照 JWT userId 取得 ticket_recipient 列表")
    public ResponseEntity<ApiResponse<List<TicketRecipient>>> myTickets(@RequestHeader(value="Authorization", required=false) String authHeader) {
        try {
            Long userId = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtTokenUtil.validateToken(token)) {
                    userId = jwtTokenUtil.getUserIdFromToken(token);
                }
            }
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("未授權"));
            }
            List<TicketRecipient> list = ticketRecipientRepository.findByOwnerUserId(userId);
            return ResponseEntity.ok(ApiResponse.success(list));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("查詢失敗"));
        }
    }

    // 範例：圖片上傳直接解析（預設註解）
    // @PostMapping(value = "/decodeQRCode", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    // @Operation(summary = "解析上傳的 QR 圖片", description = "示範如何使用 ZXing 解析圖片")
    // public ResponseEntity<ApiResponse<String>> decodeQRCode(@RequestPart("file") MultipartFile file) { return ResponseEntity.ok(ApiResponse.success("demo")); }

    // ====== 請求模型 ======
    @lombok.Data
    public static class GenerateQrRequest {
        @NotEmpty
        private List<String> ticketRecipientIds;
    }

    @lombok.Data
    public static class RedeemInfoRequest {
        @NotBlank
        private String decodedText;
        private Long storeUserId;
    }

    @lombok.Data
    public static class RedeemRequest {
        @NotBlank
        private String decodedText;
        private Long storeUserId;
        private Long operatorUserId; // 寫入 TicketSerial.redeemedBy
    }
}

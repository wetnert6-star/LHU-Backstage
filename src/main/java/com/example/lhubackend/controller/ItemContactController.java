package com.example.lhubackend.controller;

import com.example.lhubackend.dto.request.ItemContactRequest;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.ItemContactResponse;
import com.example.lhubackend.entity.ItemContactRecord;
import com.example.lhubackend.service.ItemContactRecordService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 聯絡記錄控制器
 * 二手市集聯絡功能，需要登入才能使用
 */
@Slf4j
@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
@Tag(name = "聯絡記錄API", description = "商品聯絡記錄管理相關API")
@Validated
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ItemContactController {

    private final ItemContactRecordService contactRecordService;

    @Operation(summary = "創建聯絡記錄", description = "創建商品聯絡記錄")
    @PostMapping("/records")
    public ApiResponse<ItemContactRecord> createContactRecord(
            @Parameter(description = "聯絡記錄資訊", required = true)
            @RequestBody @Valid ItemContactRequest request) {
        
        try {
            ItemContactRecord record = contactRecordService.createContactRecord(request);
            return ApiResponse.success("聯絡記錄創建成功", record);
        } catch (Exception e) {
            log.error("創建聯絡記錄失敗", e);
            return ApiResponse.error("創建聯絡記錄失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "獲取商品聯絡記錄", description = "根據商品ID獲取聯絡記錄列表")
    @GetMapping("/records/item/{itemId}")
    public ApiResponse<List<ItemContactResponse>> getContactRecordsByItemId(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId) {
        
        try {
            List<ItemContactResponse> records = contactRecordService.getContactRecordsByItemId(itemId);
            return ApiResponse.success("獲取聯絡記錄成功", records);
        } catch (Exception e) {
            log.error("獲取商品聯絡記錄失敗", e);
            return ApiResponse.error("獲取聯絡記錄失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "獲取用戶聯絡記錄", description = "根據用戶ID獲取聯絡記錄列表")
    @GetMapping("/records/user/{userId}")
    public ApiResponse<List<ItemContactResponse>> getContactRecordsByUserId(
            @Parameter(description = "用戶ID", required = true)
            @PathVariable Long userId) {
        
        try {
            List<ItemContactResponse> records = contactRecordService.getContactRecordsByUserId(userId);
            return ApiResponse.success("獲取聯絡記錄成功", records);
        } catch (Exception e) {
            log.error("獲取用戶聯絡記錄失敗", e);
            return ApiResponse.error("獲取聯絡記錄失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新聯絡記錄狀態", description = "更新聯絡記錄的狀態")
    @PutMapping("/records/{recordId}/status")
    public ApiResponse<Void> updateContactStatus(
            @Parameter(description = "記錄ID", required = true)
            @PathVariable Long recordId,
            @Parameter(description = "新狀態", required = true)
            @RequestParam Byte status) {
        
        try {
            contactRecordService.updateContactStatus(recordId, status);
            return ApiResponse.success("聯絡記錄狀態更新成功", null);
        } catch (Exception e) {
            log.error("更新聯絡記錄狀態失敗", e);
            return ApiResponse.error("更新聯絡記錄狀態失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "檢查聯絡記錄是否存在", description = "檢查指定商品和用戶是否已有聯絡記錄")
    @GetMapping("/records/exists")
    public ApiResponse<Boolean> checkContactRecordExists(
            @Parameter(description = "商品ID", required = true)
            @RequestParam Long itemId,
            @Parameter(description = "用戶ID", required = true)
            @RequestParam Long userId) {
        
        try {
            boolean exists = contactRecordService.existsContactRecord(itemId, userId);
            return ApiResponse.success("檢查完成", exists);
        } catch (Exception e) {
            log.error("檢查聯絡記錄失敗", e);
            return ApiResponse.error("檢查聯絡記錄失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "刪除聯絡記錄", description = "刪除指定的聯絡記錄")
    @DeleteMapping("/records/{recordId}")
    public ApiResponse<Void> deleteContactRecord(
            @Parameter(description = "記錄ID", required = true)
            @PathVariable Long recordId) {
        
        try {
            contactRecordService.deleteContactRecord(recordId);
            return ApiResponse.success("聯絡記錄刪除成功", null);
        } catch (Exception e) {
            log.error("刪除聯絡記錄失敗", e);
            return ApiResponse.error("刪除聯絡記錄失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "批量更新聯絡記錄狀態", description = "批量更新多個聯絡記錄的狀態")
    @PutMapping("/records/batch-status")
    public ApiResponse<Void> batchUpdateContactStatus(
            @Parameter(description = "記錄ID列表", required = true)
            @RequestParam List<Long> recordIds,
            @Parameter(description = "新狀態", required = true)
            @RequestParam Byte status) {
        
        try {
            contactRecordService.batchUpdateContactStatus(recordIds, status);
            return ApiResponse.success("批量更新聯絡記錄狀態成功", null);
        } catch (Exception e) {
            log.error("批量更新聯絡記錄狀態失敗", e);
            return ApiResponse.error("批量更新聯絡記錄狀態失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "統計商品聯絡數", description = "統計指定商品的聯絡人數")
    @GetMapping("/statistics/item/{itemId}")
    public ApiResponse<Long> countContactsByItemId(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId) {
        
        try {
            Long count = contactRecordService.countContactsByItemId(itemId);
            return ApiResponse.success("統計完成", count);
        } catch (Exception e) {
            log.error("統計商品聯絡數失敗", e);
            return ApiResponse.error("統計失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "統計用戶聯絡數", description = "統計指定用戶的聯絡次數")
    @GetMapping("/statistics/user/{userId}")
    public ApiResponse<Long> countContactsByUserId(
            @Parameter(description = "用戶ID", required = true)
            @PathVariable Long userId) {
        
        try {
            Long count = contactRecordService.countContactsByUserId(userId);
            return ApiResponse.success("統計完成", count);
        } catch (Exception e) {
            log.error("統計用戶聯絡數失敗", e);
            return ApiResponse.error("統計失敗: " + e.getMessage());
        }
    }

    // ========== 後台管理API ==========

    @Operation(summary = "獲取未通知記錄", description = "獲取所有未發送通知的聯絡記錄")
    @GetMapping("/admin/unnotified")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ItemContactRecord>> getUnnotifiedRecords() {
        try {
            List<ItemContactRecord> records = contactRecordService.getUnnotifiedRecords();
            return ApiResponse.success("獲取未通知記錄成功", records);
        } catch (Exception e) {
            log.error("獲取未通知記錄失敗", e);
            return ApiResponse.error("獲取未通知記錄失敗: " + e.getMessage());
        }
    }
}

package com.example.lhubackend.controller;

import com.example.lhubackend.dto.request.MarketItemRequest;
import com.example.lhubackend.dto.request.QueryMarketItemRequest;
import com.example.lhubackend.dto.request.UpdateMarketItemStatusRequest;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.MarketItemResponse;
import com.example.lhubackend.dto.response.QueryMarketItemResponse;
import com.example.lhubackend.entity.MarketItem;
import com.example.lhubackend.service.MarketItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 二手市集商品控制器
 * 本校學生專用交易平台，需要登入才能使用
 */
@Slf4j
@RestController
@RequestMapping("/api/market-items")
@RequiredArgsConstructor
@Tag(name = "二手市集API", description = "二手市集商品管理相關API")
@Validated
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class MarketItemController {

    private final MarketItemService marketItemService;

    @Operation(summary = "創建商品", description = "創建新的二手市集商品")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<MarketItem> createMarketItem(
            @Parameter(description = "商品資訊", required = true)
            @RequestPart("marketItem") @Valid MarketItemRequest request,
            @Parameter(description = "商品圖片檔案")
            @RequestPart(value = "file", required = false) MultipartFile file) {
        
        try {
            MarketItem createdItem = marketItemService.createMarketItem(request, file);
            return ApiResponse.success("商品創建成功", createdItem);
        } catch (Exception e) {
            log.error("創建商品失敗", e);
            return ApiResponse.error("創建商品失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新商品", description = "更新現有商品資訊")
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<MarketItem> updateMarketItem(
            @Parameter(description = "商品資訊", required = true)
            @RequestPart("marketItem") @Valid MarketItemRequest request,
            @Parameter(description = "商品圖片檔案")
            @RequestPart(value = "file", required = false) MultipartFile file) {
        
        try {
            MarketItem updatedItem = marketItemService.updateMarketItem(request, file);
            return ApiResponse.success("商品更新成功", updatedItem);
        } catch (Exception e) {
            log.error("更新商品失敗", e);
            return ApiResponse.error("更新商品失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新商品圖片", description = "單獨更新商品圖片")
    @PutMapping(value = "/{itemId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<String> updateItemImage(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId,
            @Parameter(description = "商品圖片檔案", required = true)
            @RequestPart("file") MultipartFile file) {
        
        try {
            String imageName = marketItemService.updateItemImage(itemId, file);
            return ApiResponse.success("圖片更新成功", imageName);
        } catch (Exception e) {
            log.error("更新商品圖片失敗", e);
            return ApiResponse.error("更新商品圖片失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "獲取商品詳情", description = "根據ID獲取商品詳細資訊")
    @GetMapping("/items/{itemId}")
    public ApiResponse<MarketItem> getMarketItem(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId) {
        
        try {
            MarketItem item = marketItemService.getMarketItemById(itemId);
            return ApiResponse.success("獲取商品成功", item);
        } catch (Exception e) {
            log.error("獲取商品失敗", e);
            return ApiResponse.error("獲取商品失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "獲取商品列表", description = "根據條件查詢商品列表")
    @PostMapping("/items/list")
    public ApiResponse<List<MarketItemResponse>> getItemList(
            @Parameter(description = "查詢條件")
            @RequestBody MarketItemRequest request) {
        
        try {
            List<MarketItemResponse> items = marketItemService.getItemList(request);
            return ApiResponse.success("獲取商品列表成功", items);
        } catch (Exception e) {
            log.error("獲取商品列表失敗", e);
            return ApiResponse.error("獲取商品列表失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "刪除商品", description = "刪除指定商品")
    @DeleteMapping("/items/{itemId}")
    public ApiResponse<Void> deleteMarketItem(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId) {
        
        try {
            marketItemService.deleteMarketItem(itemId);
            return ApiResponse.success("商品刪除成功", null);
        } catch (Exception e) {
            log.error("刪除商品失敗", e);
            return ApiResponse.error("刪除商品失敗: " + e.getMessage());
        }
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "獲取市集統計", description = "獲取市集系統統計資料（管理員專用）")
    public ApiResponse<Map<String, Object>> getItemStatistics() {
        try {
            log.info("管理員查詢市集統計資料");
            Map<String, Object> statistics = marketItemService.getItemStatistics();
            return ApiResponse.success("獲取統計數據成功", statistics);
        } catch (Exception e) {
            log.error("獲取統計數據失敗", e);
            return ApiResponse.error("獲取統計數據失敗: " + e.getMessage());
        }
    }

    // ========== 管理端API (相容舊端點) ==========

    @Operation(summary = "獲取商品列表", description = "分頁獲取商品列表")
    @GetMapping("")
    public ApiResponse<Map<String, Object>> getMarketItems(
            @Parameter(description = "頁碼") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "狀態篩選") @RequestParam(required = false) String status,
            @Parameter(description = "類別篩選") @RequestParam(required = false) String category) {
        
        try {
            QueryMarketItemRequest request = new QueryMarketItemRequest();
            request.setPageNum(page + 1); // QueryMarketItemRequest 使用 1-based 分頁
            request.setPageSize(size);
            request.setItemStatus(status);
            request.setItemCategory(category);
            
            Map<String, Object> result = marketItemService.queryMarketItem(request);
            return ApiResponse.success("獲取商品列表成功", result);
        } catch (Exception e) {
            log.error("獲取商品列表失敗", e);
            return ApiResponse.error("獲取商品列表失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "獲取單個商品", description = "根據ID獲取商品詳情")
    @GetMapping("/{itemId}")
    public ApiResponse<MarketItem> getMarketItemById(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId) {
        
        try {
            MarketItem item = marketItemService.getMarketItemById(itemId);
            return ApiResponse.success("獲取商品成功", item);
        } catch (Exception e) {
            log.error("獲取商品失敗", e);
            return ApiResponse.error("獲取商品失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新商品狀態", description = "更新商品狀態")
    @PutMapping("/{itemId}/status")
    public ApiResponse<QueryMarketItemResponse> updateItemStatus(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId,
            @Parameter(description = "狀態更新請求")
            @RequestBody Map<String, String> statusRequest) {
        
        try {
            UpdateMarketItemStatusRequest request = new UpdateMarketItemStatusRequest();
            request.setItemId(itemId);
            request.setStatus(statusRequest.get("status"));
            
            QueryMarketItemResponse response = marketItemService.updateMarketItemStatus(request);
            return ApiResponse.success("商品狀態更新成功", response);
        } catch (Exception e) {
            log.error("更新商品狀態失敗", e);
            return ApiResponse.error("更新商品狀態失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "刪除商品", description = "刪除指定商品")
    @DeleteMapping("/{itemId}")
    public ApiResponse<Void> deleteMarketItemById(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long itemId) {
        
        try {
            marketItemService.deleteMarketItem(itemId);
            return ApiResponse.success("商品刪除成功", null);
        } catch (Exception e) {
            log.error("刪除商品失敗", e);
            return ApiResponse.error("刪除商品失敗: " + e.getMessage());
        }
    }

    // ========== 後台管理API ==========

    @Operation(summary = "後台查詢商品", description = "後台管理系統查詢商品")
    @PostMapping("/admin/query")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> queryMarketItem(
            @Parameter(description = "查詢條件")
            @RequestBody QueryMarketItemRequest request) {
        
        try {
            Map<String, Object> result = marketItemService.queryMarketItem(request);
            return ApiResponse.success("查詢商品成功", result);
        } catch (Exception e) {
            log.error("後台查詢商品失敗", e);
            return ApiResponse.error("查詢商品失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "更新商品狀態", description = "後台管理更新商品狀態")
    @PutMapping("/admin/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<QueryMarketItemResponse> updateMarketItemStatus(
            @Parameter(description = "更新狀態請求")
            @RequestBody @Valid UpdateMarketItemStatusRequest request) {
        
        try {
            QueryMarketItemResponse response = marketItemService.updateMarketItemStatus(request);
            return ApiResponse.success("商品狀態更新成功", response);
        } catch (Exception e) {
            log.error("更新商品狀態失敗", e);
            return ApiResponse.error("更新商品狀態失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "Base64圖片轉換", description = "將圖片轉換為Base64格式")
    @GetMapping("/images/{imageName}/base64")
    public ApiResponse<String> convertImageToBase64(
            @Parameter(description = "圖片名稱", required = true)
            @PathVariable String imageName) {
        
        try {
            String base64 = marketItemService.convertImageToBase64(imageName);
            return ApiResponse.success("圖片轉換成功", base64);
        } catch (Exception e) {
            log.error("圖片轉換失敗", e);
            return ApiResponse.error("圖片轉換失敗: " + e.getMessage());
        }
    }

    @Operation(summary = "Base64保存為圖片", description = "將Base64數據保存為圖片檔案")
    @PostMapping("/images/upload-base64")
    public ApiResponse<String> saveBase64AsImage(
            @Parameter(description = "Base64數據", required = true)
            @RequestParam String base64Data,
            @Parameter(description = "檔案名稱", required = true)
            @RequestParam String fileName) {
        
        try {
            String savedFileName = marketItemService.saveBase64AsImage(base64Data, fileName);
            return ApiResponse.success("圖片保存成功", savedFileName);
        } catch (Exception e) {
            log.error("圖片保存失敗", e);
            return ApiResponse.error("圖片保存失敗: " + e.getMessage());
        }
    }
}

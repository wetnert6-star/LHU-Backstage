package com.example.lhubackend.service;

import com.example.lhubackend.dto.request.MarketItemRequest;
import com.example.lhubackend.dto.request.QueryMarketItemRequest;
import com.example.lhubackend.dto.request.UpdateMarketItemStatusRequest;
import com.example.lhubackend.dto.response.MarketItemResponse;
import com.example.lhubackend.dto.response.QueryMarketItemResponse;
import com.example.lhubackend.entity.MarketItem;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 商品服務接口
 */
public interface MarketItemService {

    /**
     * 創建商品
     */
    MarketItem createMarketItem(MarketItemRequest request, MultipartFile file);

    /**
     * 更新商品
     */
    MarketItem updateMarketItem(MarketItemRequest request, MultipartFile file);

    /**
     * 更新商品圖片
     */
    String updateItemImage(Long itemId, MultipartFile file);

    /**
     * 根據ID查詢商品
     */
    MarketItem getMarketItemById(Long itemId);

    /**
     * 獲取商品列表
     */
    List<MarketItemResponse> getItemList(MarketItemRequest request);

    /**
     * 查詢商品（後台管理）
     */
    Map<String, Object> queryMarketItem(QueryMarketItemRequest request);

    /**
     * 更新商品狀態
     */
    QueryMarketItemResponse updateMarketItemStatus(UpdateMarketItemStatusRequest request);

    /**
     * 刪除商品
     */
    void deleteMarketItem(Long itemId);

    /**
     * 自動更新過期商品狀態
     */
    void updateExpiredItemsStatus();

    /**
     * 統計商品數據
     */
    Map<String, Object> getItemStatistics();

    /**
     * 將圖片轉換為Base64
     */
    String convertImageToBase64(String imagePath);

    /**
     * 將Base64轉換為圖片文件
     */
    String saveBase64AsImage(String base64Data, String fileName);
}

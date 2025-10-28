package com.example.lhubackend.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

/**
 * 二手市集管理系統API服務接口
 */
public interface MarketplaceApiService {
    
    /**
     * 創建商品
     */
    Map<String, Object> createItem(String title, String description, String price, 
                                   String category, String condition, MultipartFile[] images,
                                   String contactPhone, String location, String tags, Long userId);
    
    /**
     * 獲取商品列表
     */
    Map<String, Object> getItemList(int page, int size, String category, String condition,
                                    String priceMin, String priceMax, String sort, String direction);
    
    /**
     * 獲取商品詳情
     */
    Map<String, Object> getItemDetails(Long id);
    
    /**
     * 更新商品
     */
    Map<String, Object> updateItem(Long id, String title, String description, String price,
                                   String category, String condition, MultipartFile[] images,
                                   String contactPhone, String location, String tags, Long userId, String role);
    
    /**
     * 刪除商品
     */
    Map<String, Object> deleteItem(Long id, Long userId, String role);
    
    /**
     * 按類別查詢商品
     */
    Map<String, Object> getItemsByCategory(String category, int page, int size, String condition,
                                           String priceMin, String priceMax, String sort, String direction);
    
    /**
     * 搜尋商品
     */
    Map<String, Object> searchItems(String keyword, int page, int size, String category,
                                    String condition, String priceMin, String priceMax);
    
    /**
     * 獲取統計資料
     */
    Map<String, Object> getStatistics(String period, String userId);
}

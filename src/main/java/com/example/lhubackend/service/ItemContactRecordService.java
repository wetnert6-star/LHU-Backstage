package com.example.lhubackend.service;

import com.example.lhubackend.dto.request.ItemContactRequest;
import com.example.lhubackend.dto.response.ItemContactResponse;
import com.example.lhubackend.entity.ItemContactRecord;

import java.util.List;

/**
 * 聯絡記錄服務接口
 */
public interface ItemContactRecordService {

    /**
     * 創建聯絡記錄
     */
    ItemContactRecord createContactRecord(ItemContactRequest request);

    /**
     * 根據商品ID查詢聯絡記錄
     */
    List<ItemContactResponse> getContactRecordsByItemId(Long itemId);

    /**
     * 根據用戶ID查詢聯絡記錄
     */
    List<ItemContactResponse> getContactRecordsByUserId(Long userId);

    /**
     * 更新聯絡記錄狀態
     */
    void updateContactStatus(Long recordId, Byte status);

    /**
     * 檢查是否已存在聯絡記錄（去重邏輯）
     */
    boolean existsContactRecord(Long itemId, Long userId);

    /**
     * 刪除聯絡記錄
     */
    void deleteContactRecord(Long recordId);

    /**
     * 獲取未通知的聯絡記錄
     */
    List<ItemContactRecord> getUnnotifiedRecords();

    /**
     * 批量更新聯絡記錄狀態
     */
    void batchUpdateContactStatus(List<Long> recordIds, Byte status);

    /**
     * 統計聯絡記錄數據
     */
    Long countContactsByItemId(Long itemId);
    
    Long countContactsByUserId(Long userId);
}

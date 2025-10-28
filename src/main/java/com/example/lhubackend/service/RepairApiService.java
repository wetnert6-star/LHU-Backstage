package com.example.lhubackend.service;

import java.time.LocalDateTime;
import java.util.Map;

public interface RepairApiService {

    /**
     * 提交報修申請
     */
    Map<String, Object> submitRepair(Map<String, Object> repairData, String currentUsername);

    /**
     * 查詢所有報修單
     */
    Map<String, Object> getAllRepairs(int page, int size, String sort, String direction, String currentUsername, String currentRole);

    /**
     * 查詢特定報修單
     */
    Map<String, Object> getRepairById(Long id, String currentUsername, String currentRole);

    /**
     * 管理員獲取所有報修單
     */
    Map<String, Object> getAdminRepairs(String currentUsername);

    /**
     * 獲取我的報修記錄
     */
    Map<String, Object> getMyRepairs(String currentUsername);

    /**
     * 按狀態查詢報修單
     */
    Map<String, Object> getRepairsByStatus(String status, String currentUsername, String currentRole);

    /**
     * 管理員更新報修狀態
     */
    Map<String, Object> updateRepairStatusByAdmin(Long id, Map<String, Object> statusData, String currentUsername);

    /**
     * 用戶更新報修狀態
     */
    Map<String, Object> updateRepairStatus(Long id, Map<String, String> statusData, String currentUsername, String currentRole);

    /**
     * 按類別查詢報修單
     */
    Map<String, Object> getRepairsByCategory(String category, String currentUsername, String currentRole);

    /**
     * 查詢今日報修單
     */
    Map<String, Object> getTodayRepairs(String currentUsername, String currentRole);

    /**
     * 按時間範圍查詢
     */
    Map<String, Object> getRepairsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, String currentUsername, String currentRole);

    /**
     * 搜尋報修單
     */
    Map<String, Object> searchRepairs(String keyword, String currentUsername, String currentRole);

    /**
     * 刪除報修單
     */
    Map<String, Object> deleteRepair(Long id, String currentUsername);

    /**
     * 獲取統計資料
     */
    Map<String, Object> getStatistics(String currentUsername);
}

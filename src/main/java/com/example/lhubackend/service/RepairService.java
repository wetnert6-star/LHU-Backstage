package com.example.lhubackend.service;

import com.example.lhubackend.dto.request.RepairRequest;
import com.example.lhubackend.dto.response.RepairResponse;
import com.example.lhubackend.entity.Repair;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface RepairService {
    
    /**
     * 建立新的報修單
     */
    RepairResponse createRepair(RepairRequest request, String createdBy);
    
    /**
     * 根據ID查詢報修單
     */
    RepairResponse getRepairById(Long repairId);
    
    /**
     * 查詢所有報修單
     */
    List<RepairResponse> getAllRepairs();
    
    /**
     * 分頁查詢報修單
     */
    Page<RepairResponse> getAllRepairs(Pageable pageable);
    
    /**
     * 根據狀態查詢報修單
     */
    List<RepairResponse> getRepairsByStatus(Repair.RepairStatus status);
    
    /**
     * 根據創建者查詢報修單
     */
    List<RepairResponse> getRepairsByCreatedBy(String createdBy);
    
    /**
     * 根據狀態分頁查詢報修單
     */
    Page<RepairResponse> getRepairsByStatus(Repair.RepairStatus status, Pageable pageable);
    
    /**
     * 更新報修單狀態
     */
    RepairResponse updateRepairStatus(Long repairId, Repair.RepairStatus status, String updatedBy);
    
    /**
     * 搜尋報修單
     */
    List<RepairResponse> searchRepairs(String keyword);
    
    /**
     * 分頁搜尋報修單
     */
    Page<RepairResponse> searchRepairs(String keyword, Pageable pageable);
    
    /**
     * 根據類別查詢報修單
     */
    List<RepairResponse> getRepairsByCategory(String category);
    
    /**
     * 根據時間範圍查詢報修單
     */
    List<RepairResponse> getRepairsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查詢今日報修單
     */
    List<RepairResponse> getTodayRepairs();
    
    /**
     * 刪除報修單
     */
    void deleteRepair(Long repairId);
}

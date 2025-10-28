package com.example.lhubackend.repository;

import com.example.lhubackend.entity.RepairHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairHistoryRepository extends JpaRepository<RepairHistory, Long> {
    
    /**
     * 根據報修單ID查詢歷史記錄
     */
    List<RepairHistory> findByRepairIdOrderByChangedAtDesc(Long repairId);
    
    /**
     * 根據報修單ID和操作者查詢歷史記錄
     */
    List<RepairHistory> findByRepairIdAndChangedBy(Long repairId, String changedBy);
}

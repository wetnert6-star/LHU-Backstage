package com.example.lhubackend.repository;

import com.example.lhubackend.entity.Repair;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RepairRepository extends JpaRepository<Repair, Long> {
    
    /**
     * 根據狀態查詢報修單
     */
    List<Repair> findByStatus(Repair.RepairStatus status);
    
    /**
     * 根據狀態分頁查詢報修單
     */
    Page<Repair> findByStatus(Repair.RepairStatus status, Pageable pageable);
    
    /**
     * 根據創建者查詢報修單
     */
    List<Repair> findByCreatedByOrderByCreatedAtDesc(String createdBy);
    
    /**
     * 根據類別查詢報修單
     */
    List<Repair> findByCategory(String category);
    
    /**
     * 根據地點查詢報修單
     */
    List<Repair> findByLocationContaining(String location);
    
    /**
     * 根據時間範圍查詢報修單
     */
    List<Repair> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根據建立時間查詢今日報修單
     */
    @Query("SELECT r FROM Repair r WHERE FUNCTION('DATE', r.createdAt) = CURRENT_DATE")
    List<Repair> findTodayRepairs();
    
    /**
     * 統計各狀態的報修單數量
     */
    @Query("SELECT r.status, COUNT(r) FROM Repair r GROUP BY r.status")
    List<Object[]> countByStatus();
    
    /**
     * 根據關鍵字搜尋報修單（搜尋描述和地點）
     */
    @Query("SELECT r FROM Repair r WHERE " +
           "r.description LIKE %:keyword% OR " +
           "r.location LIKE %:keyword% OR " +
           "r.category LIKE %:keyword%")
    List<Repair> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * 分頁搜尋報修單
     */
    @Query("SELECT r FROM Repair r WHERE " +
           "r.description LIKE %:keyword% OR " +
           "r.location LIKE %:keyword% OR " +
           "r.category LIKE %:keyword%")
    Page<Repair> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}

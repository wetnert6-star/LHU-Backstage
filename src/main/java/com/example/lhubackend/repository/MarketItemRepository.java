package com.example.lhubackend.repository;

import com.example.lhubackend.entity.MarketItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品數據訪問接口
 */
@Repository
public interface MarketItemRepository extends JpaRepository<MarketItem, Long>, JpaSpecificationExecutor<MarketItem> {

    /**
     * 根據委託人ID查詢商品
     */
    List<MarketItem> findByItemPrincipal(Long itemPrincipal);

    /**
     * 根據商品狀態查詢商品
     */
    List<MarketItem> findByItemStatus(Byte itemStatus);

    /**
     * 根據商品分類查詢商品
     */
    List<MarketItem> findByItemCategory(Byte itemCategory);

    /**
     * 查詢指定狀態且未過期的商品
     */
    @Query("SELECT m FROM MarketItem m WHERE m.itemStatus = :status AND m.itemEndDate >= :currentTime")
    List<MarketItem> findActiveItemsByStatus(@Param("status") Byte status, @Param("currentTime") LocalDateTime currentTime);

    /**
     * 查詢過期但狀態為拍賣中的商品
     */
    @Query("SELECT m FROM MarketItem m WHERE m.itemStatus = :status AND m.itemEndDate < :currentTime")
    List<MarketItem> findExpiredItemsByStatus(@Param("status") Byte status, @Param("currentTime") LocalDateTime currentTime);

    /**
     * 根據商品名稱模糊查詢
     */
    @Query("SELECT m FROM MarketItem m WHERE m.itemName LIKE %:itemName%")
    List<MarketItem> findByItemNameContaining(@Param("itemName") String itemName);

    /**
     * 查詢指定用戶的商品
     */
    @Query("SELECT m FROM MarketItem m WHERE m.itemPrincipal = :userId AND m.itemStatus != :excludeStatus")
    List<MarketItem> findByUserExcludingStatus(@Param("userId") Long userId, @Param("excludeStatus") Byte excludeStatus);

    /**
     * 查詢指定時間範圍內創建的商品
     */
    @Query("SELECT m FROM MarketItem m WHERE m.createTime BETWEEN :startTime AND :endTime")
    List<MarketItem> findByCreateTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 統計各狀態商品數量
     */
    @Query("SELECT m.itemStatus, COUNT(m) FROM MarketItem m GROUP BY m.itemStatus")
    List<Object[]> countByStatus();

    /**
     * 統計各分類商品數量
     */
    @Query("SELECT m.itemCategory, COUNT(m) FROM MarketItem m GROUP BY m.itemCategory")
    List<Object[]> countByCategory();
}

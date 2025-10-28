package com.example.lhubackend.repository;

import com.example.lhubackend.entity.ItemContactRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 聯絡記錄數據訪問接口
 */
@Repository
public interface ItemContactRecordRepository extends JpaRepository<ItemContactRecord, Long> {

    /**
     * 根據商品ID查詢聯絡記錄
     */
    List<ItemContactRecord> findByItemId(Long itemId);

    /**
     * 根據用戶ID查詢聯絡記錄
     */
    List<ItemContactRecord> findByUserId(Long userId);

    /**
     * 根據聯絡狀態查詢記錄
     */
    List<ItemContactRecord> findByContactStatus(Byte contactStatus);

    /**
     * 根據商品ID和用戶ID查詢聯絡記錄
     */
    Optional<ItemContactRecord> findByItemIdAndUserId(Long itemId, Long userId);

    /**
     * 查詢指定商品的所有聯絡記錄，按創建時間降序排列
     */
    @Query("SELECT icr FROM ItemContactRecord icr WHERE icr.itemId = :itemId ORDER BY icr.createTime DESC")
    List<ItemContactRecord> findByItemIdOrderByCreateTimeDesc(@Param("itemId") Long itemId);

    /**
     * 查詢指定用戶的所有聯絡記錄，按創建時間降序排列
     */
    @Query("SELECT icr FROM ItemContactRecord icr WHERE icr.userId = :userId ORDER BY icr.createTime DESC")
    List<ItemContactRecord> findByUserIdOrderByCreateTimeDesc(@Param("userId") Long userId);

    /**
     * 查詢未通知的聯絡記錄
     */
    @Query("SELECT icr FROM ItemContactRecord icr WHERE icr.contactStatus = 0 ORDER BY icr.createTime ASC")
    List<ItemContactRecord> findUnnotifiedRecords();

    /**
     * 統計指定商品的聯絡人數
     */
    @Query("SELECT COUNT(DISTINCT icr.userId) FROM ItemContactRecord icr WHERE icr.itemId = :itemId")
    Long countDistinctUsersByItemId(@Param("itemId") Long itemId);

    /**
     * 統計指定用戶的聯絡次數
     */
    @Query("SELECT COUNT(icr) FROM ItemContactRecord icr WHERE icr.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    /**
     * 查詢指定商品是否已有該用戶的聯絡記錄
     */
    @Query("SELECT CASE WHEN COUNT(icr) > 0 THEN true ELSE false END FROM ItemContactRecord icr WHERE icr.itemId = :itemId AND icr.userId = :userId")
    boolean existsByItemIdAndUserId(@Param("itemId") Long itemId, @Param("userId") Long userId);
}

package com.example.lhubackend.repository;

import com.example.lhubackend.entity.Poll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投票 Repository
 */
@Repository
public interface PollRepository extends JpaRepository<Poll, Long> {

    /**
     * 查詢所有進行中的投票（分頁）
     */
    Page<Poll> findByStatus(Poll.PollStatus status, Pageable pageable);

    /**
     * 根據投票類型查詢投票
     */
    List<Poll> findByTypeAndStatusOrderByCreatedAtDesc(Poll.PollType type, Poll.PollStatus status);

    /**
     * 查詢指定創建者的投票
     */
    Page<Poll> findByCreatedByOrderByCreatedAtDesc(Long createdBy, Pageable pageable);

    /**
     * 查詢進行中的投票
     */
    @Query("SELECT p FROM Poll p WHERE p.status = 'ACTIVE' AND p.startDate <= :now AND p.endDate > :now ORDER BY p.createdAt DESC")
    List<Poll> findActivePollsAt(@Param("now") LocalDateTime now);

    /**
     * 查詢即將結束的投票（24小時內）
     */
    @Query("SELECT p FROM Poll p WHERE p.status = 'ACTIVE' AND p.endDate BETWEEN :now AND :endTime ORDER BY p.endDate ASC")
    List<Poll> findPollsEndingSoon(@Param("now") LocalDateTime now, @Param("endTime") LocalDateTime endTime);

    /**
     * 查詢已過期但狀態還是 ACTIVE 的投票
     */
    @Query("SELECT p FROM Poll p WHERE p.status = 'ACTIVE' AND p.endDate < :now")
    List<Poll> findExpiredActivePolls(@Param("now") LocalDateTime now);

    /**
     * 根據標題搜尋投票
     */
    @Query("SELECT p FROM Poll p WHERE p.title LIKE %:keyword% OR p.description LIKE %:keyword% ORDER BY p.createdAt DESC")
    List<Poll> searchPollsByKeyword(@Param("keyword") String keyword);

    /**
     * 統計各狀態的投票數量
     */
    @Query("SELECT p.status, COUNT(p) FROM Poll p GROUP BY p.status")
    List<Object[]> countByStatus();

    /**
     * 統計各類型的投票數量
     */
    @Query("SELECT p.type, COUNT(p) FROM Poll p GROUP BY p.type")
    List<Object[]> countByType();

    /**
     * 查詢熱門投票（參與人數最多）
     */
    @Query("SELECT p FROM Poll p WHERE p.status = 'ACTIVE' ORDER BY p.currentParticipants DESC")
    List<Poll> findPopularPolls(Pageable pageable);

    /**
     * 查詢最新投票
     */
    @Query("SELECT p FROM Poll p WHERE p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    List<Poll> findLatestPolls(Pageable pageable);

    /**
     * 查詢指定時間範圍內的投票
     */
    @Query("SELECT p FROM Poll p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Poll> findPollsInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 檢查用戶是否為投票創建者
     */
    @Query("SELECT COUNT(p) > 0 FROM Poll p WHERE p.pollId = :pollId AND p.createdBy = :userId")
    boolean isPollCreator(@Param("pollId") Long pollId, @Param("userId") Long userId);

    /**
     * 獲取用戶可參與的投票（排除已投票的）
     */
    @Query("SELECT p FROM Poll p WHERE p.status = 'ACTIVE' AND p.startDate <= :now AND p.endDate > :now " +
           "AND p.pollId NOT IN (SELECT v.pollId FROM Vote v WHERE v.userId = :userId)")
    List<Poll> findAvailablePollsForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}

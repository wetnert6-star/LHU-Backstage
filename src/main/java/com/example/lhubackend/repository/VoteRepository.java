package com.example.lhubackend.repository;

import com.example.lhubackend.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 投票記錄 Repository
 */
@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    /**
     * 檢查用戶是否已對某投票進行投票
     */
    boolean existsByPollIdAndUserId(Long pollId, Long userId);

    /**
     * 獲取用戶在某投票中的投票記錄
     */
    Optional<Vote> findByPollIdAndUserId(Long pollId, Long userId);

    /**
     * 根據投票ID查詢所有投票記錄
     */
    List<Vote> findByPollIdOrderByCreatedAtDesc(Long pollId);

    /**
     * 根據選項ID查詢投票記錄
     */
    List<Vote> findByOptionIdOrderByCreatedAtDesc(Long optionId);

    /**
     * 根據用戶ID查詢投票記錄
     */
    List<Vote> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 統計投票的總參與人數
     */
    @Query("SELECT COUNT(DISTINCT v.userId) FROM Vote v WHERE v.pollId = :pollId AND v.userId IS NOT NULL")
    Integer countDistinctUsersByPollId(@Param("pollId") Long pollId);

    /**
     * 統計投票的總票數（包含匿名）
     */
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.pollId = :pollId")
    Integer countTotalVotesByPollId(@Param("pollId") Long pollId);

    /**
     * 統計某選項的投票數
     */
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.optionId = :optionId")
    Integer countVotesByOptionId(@Param("optionId") Long optionId);

    /**
     * 查詢投票的投票分布
     */
    @Query("SELECT v.optionId, COUNT(v) FROM Vote v WHERE v.pollId = :pollId GROUP BY v.optionId ORDER BY COUNT(v) DESC")
    List<Object[]> getVoteDistribution(@Param("pollId") Long pollId);

    /**
     * 檢查IP是否已投票（用於匿名投票限制）
     */
    boolean existsByPollIdAndVoterIp(Long pollId, String voterIp);

    /**
     * 查詢指定時間範圍內的投票記錄
     */
    @Query("SELECT v FROM Vote v WHERE v.createdAt BETWEEN :startDate AND :endDate ORDER BY v.createdAt DESC")
    List<Vote> findVotesInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 查詢最近的投票記錄
     */
    @Query("SELECT v FROM Vote v ORDER BY v.createdAt DESC")
    List<Vote> findRecentVotes(org.springframework.data.domain.Pageable pageable);

    /**
     * 統計每日投票數量
     */
    @Query("SELECT DATE(v.createdAt), COUNT(v) FROM Vote v WHERE v.pollId = :pollId GROUP BY DATE(v.createdAt) ORDER BY DATE(v.createdAt)")
    List<Object[]> getDailyVoteCount(@Param("pollId") Long pollId);

    /**
     * 刪除投票的所有投票記錄
     */
    void deleteByPollId(Long pollId);

    /**
     * 刪除用戶的投票記錄
     */
    void deleteByPollIdAndUserId(Long pollId, Long userId);
}

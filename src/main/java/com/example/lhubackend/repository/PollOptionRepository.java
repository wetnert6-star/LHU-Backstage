package com.example.lhubackend.repository;

import com.example.lhubackend.entity.PollOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 投票選項 Repository
 */
@Repository
public interface PollOptionRepository extends JpaRepository<PollOption, Long> {

    /**
     * 根據投票ID查詢所有選項（按顯示順序排序）
     */
    List<PollOption> findByPollIdAndIsActiveTrueOrderByDisplayOrder(Long pollId);

    /**
     * 根據投票ID查詢所有選項（包含非啟用的）
     */
    List<PollOption> findByPollIdOrderByDisplayOrder(Long pollId);

    /**
     * 查詢投票的獲勝選項（投票數最多）
     */
    @Query("SELECT po FROM PollOption po WHERE po.pollId = :pollId AND po.isActive = true ORDER BY po.voteCount DESC")
    List<PollOption> findWinningOptions(@Param("pollId") Long pollId);

    /**
     * 統計投票的總票數
     */
    @Query("SELECT COALESCE(SUM(po.voteCount), 0) FROM PollOption po WHERE po.pollId = :pollId AND po.isActive = true")
    Integer sumVotesByPollId(@Param("pollId") Long pollId);

    /**
     * 查詢投票數最多的選項
     */
    @Query("SELECT po FROM PollOption po WHERE po.pollId = :pollId AND po.isActive = true AND po.voteCount = " +
           "(SELECT MAX(po2.voteCount) FROM PollOption po2 WHERE po2.pollId = :pollId AND po2.isActive = true)")
    List<PollOption> findTopVotedOptions(@Param("pollId") Long pollId);

    /**
     * 檢查選項是否屬於指定投票
     */
    @Query("SELECT COUNT(po) > 0 FROM PollOption po WHERE po.optionId = :optionId AND po.pollId = :pollId")
    boolean isOptionBelongsToPoll(@Param("optionId") Long optionId, @Param("pollId") Long pollId);

    /**
     * 獲取投票選項統計
     */
    @Query("SELECT po.optionText, po.voteCount, " +
           "(po.voteCount * 100.0 / NULLIF((SELECT SUM(po2.voteCount) FROM PollOption po2 WHERE po2.pollId = :pollId AND po2.isActive = true), 0)) as percentage " +
           "FROM PollOption po WHERE po.pollId = :pollId AND po.isActive = true ORDER BY po.displayOrder")
    List<Object[]> getPollStatistics(@Param("pollId") Long pollId);

    /**
     * 刪除投票的所有選項
     */
    void deleteByPollId(Long pollId);
}

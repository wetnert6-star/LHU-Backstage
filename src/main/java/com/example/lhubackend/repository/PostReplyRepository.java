package com.example.lhubackend.repository;

import com.example.lhubackend.entity.PostReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 留言回覆Repository
 */
@Repository
public interface PostReplyRepository extends JpaRepository<PostReply, Long> {

    /**
     * 查詢留言的所有回覆
     */
    List<PostReply> findByPostIdOrderByCreateTimeAsc(Long postId);

    /**
     * 統計留言的回覆數
     */
    long countByPostId(Long postId);

    /**
     * 查詢用戶的所有回覆
     */
    List<PostReply> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 批量查詢多個留言的回覆數
     */
    @Query("SELECT pr.postId, COUNT(pr) FROM PostReply pr " +
           "WHERE pr.postId IN :postIds " +
           "GROUP BY pr.postId")
    List<Object[]> countRepliesByPostIds(@Param("postIds") List<Long> postIds);

    /**
     * 統計用戶回覆數
     */
    long countByUserId(Long userId);
}

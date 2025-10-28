package com.example.lhubackend.repository;

import com.example.lhubackend.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 留言Repository
 */
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * 根據關鍵字搜尋留言（包含留言內容和回覆內容）
     */
    @Query("SELECT DISTINCT p FROM Post p " +
           "LEFT JOIN PostReply pr ON p.postId = pr.postId " +
           "WHERE (:keyword IS NULL OR " +
           "       p.postContent LIKE %:keyword% OR " +
           "       pr.content LIKE %:keyword%) " +
           "AND p.createTime >= :startTime " +
           "AND (:postStatus IS NULL OR p.postStatus = :postStatus)")
    Page<Post> findPostsWithKeyword(@Param("keyword") String keyword,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("postStatus") Byte postStatus,
                                   Pageable pageable);

    /**
     * 查詢指定天數內的留言
     */
    @Query("SELECT p FROM Post p " +
           "WHERE p.createTime >= :startTime " +
           "AND (:postStatus IS NULL OR p.postStatus = :postStatus)")
    Page<Post> findPostsWithinDays(@Param("startTime") LocalDateTime startTime,
                                  @Param("postStatus") Byte postStatus,
                                  Pageable pageable);

    /**
     * 根據用戶ID查詢留言
     */
    List<Post> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 統計用戶留言數
     */
    long countByUserId(Long userId);
}

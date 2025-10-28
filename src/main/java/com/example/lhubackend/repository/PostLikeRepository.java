package com.example.lhubackend.repository;

import com.example.lhubackend.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 留言按讚Repository
 */
@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    /**
     * 查詢用戶對特定留言的按讚記錄
     */
    Optional<PostLike> findByPostIdAndUserId(Long postId, Long userId);

    /**
     * 統計留言的按讚數
     */
    long countByPostId(Long postId);

    /**
     * 查詢留言的所有按讚記錄
     */
    List<PostLike> findByPostIdOrderByCreateTimeDesc(Long postId);

    /**
     * 查詢用戶的所有按讚記錄
     */
    List<PostLike> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 批量查詢多個留言的按讚數
     */
    @Query("SELECT pl.postId, COUNT(pl) FROM PostLike pl " +
           "WHERE pl.postId IN :postIds " +
           "GROUP BY pl.postId")
    List<Object[]> countLikesByPostIds(@Param("postIds") List<Long> postIds);

    /**
     * 查詢用戶對多個留言的按讚狀態
     */
    @Query("SELECT pl.postId FROM PostLike pl " +
           "WHERE pl.postId IN :postIds AND pl.userId = :userId")
    List<Long> findLikedPostIdsByUser(@Param("postIds") List<Long> postIds, 
                                     @Param("userId") Long userId);
}

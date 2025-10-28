package com.example.lhubackend.service;

import com.example.lhubackend.dto.*;
import java.util.Map;

/**
 * 留言服務接口
 */
public interface PostService {

    /**
     * 發表留言
     */
    Map<String, Object> createPost(PostRequest request);

    /**
     * 更新留言
     */
    Map<String, Object> updatePost(PostRequest request);

    /**
     * 取得留言清單（支援分頁、排序、搜尋）
     */
    PageResponse<PostResponse> getPosts(PostQueryRequest request, Long currentUserId);

    /**
     * 切換按讚狀態
     */
    Map<String, Object> toggleLike(LikeToggleRequest request);

    /**
     * 新增回覆
     */
    Map<String, Object> createReply(PostReplyRequest request);

    /**
     * 關閉留言回覆功能
     */
    Map<String, Object> closeReply(CloseReplyRequest request);

    /**
     * 獲取統計資料（僅管理員）
     */
    Map<String, Object> getStatistics();

    /**
     * 獲取我的留言
     */
    Map<String, Object> getMyPosts(Long userId, int page, int size);

    /**
     * 舉報留言
     */
    Map<String, Object> reportPost(Long postId, Long reporterId, String reason);

    /**
     * 刪除留言（僅管理員）
     */
    Map<String, Object> deletePost(Long postId, Long adminUserId);
}

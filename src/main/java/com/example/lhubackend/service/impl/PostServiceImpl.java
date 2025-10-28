package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.*;
import com.example.lhubackend.entity.Post;
import com.example.lhubackend.entity.PostLike;
import com.example.lhubackend.entity.PostReply;
import com.example.lhubackend.exception.BusinessException;
import com.example.lhubackend.repository.PostLikeRepository;
import com.example.lhubackend.repository.PostReplyRepository;
import com.example.lhubackend.repository.PostRepository;
import com.example.lhubackend.service.PostService;
import com.example.lhubackend.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 留言服務實現類
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final PostReplyRepository postReplyRepository;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    @Override
    @Transactional
    public Map<String, Object> createPost(PostRequest request) {
        try {
            // 創建留言實體
            Post post = new Post();
            post.setPostId(snowflakeIdGenerator.nextId());
            post.setUserId(request.getUserId());
            post.setUserName(request.getUserName());
            post.setPostContent(request.getPostContent());
            post.setPostStatus((byte) 0); // 默認可留言

            // 保存留言
            Post savedPost = postRepository.save(post);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "留言發表成功");
            result.put("postId", savedPost.getPostId());

            return result;

        } catch (Exception e) {
            log.error("發表留言失敗: {}", e.getMessage(), e);
            throw new BusinessException("發表留言失敗: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> updatePost(PostRequest request) {
        try {
            // 查詢原留言
            Post post = postRepository.findById(request.getPostId())
                    .orElseThrow(() -> new BusinessException("留言不存在"));

            // 驗證權限（只有留言作者可以修改）
            if (!post.getUserId().equals(request.getUserId())) {
                throw new BusinessException("無權限修改此留言");
            }

            // 更新留言內容
            post.setPostContent(request.getPostContent());
            if (request.getPostStatus() != null) {
                post.setPostStatus(request.getPostStatus());
            }

            postRepository.save(post);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "留言更新成功");

            return result;

        } catch (Exception e) {
            log.error("更新留言失敗: {}", e.getMessage(), e);
            throw new BusinessException("更新留言失敗: " + e.getMessage());
        }
    }

    @Override
    public PageResponse<PostResponse> getPosts(PostQueryRequest request, Long currentUserId) {
        try {
            // 防呆：補上可能缺漏的預設值，避免 NPE 造成 500
            if (request.getPage() == null || request.getPage() < 0) {
                request.setPage(0);
            }
            if (request.getSize() == null || request.getSize() <= 0) {
                request.setSize(10);
            }
            if (request.getDaysLimit() == null || request.getDaysLimit() <= 0) {
                request.setDaysLimit(30);
            }
            if (request.getSortBy() == null || request.getSortBy().isBlank()) {
                request.setSortBy("createTime");
            }
            if (request.getSortOrder() == null || request.getSortOrder().isBlank()) {
                request.setSortOrder("desc");
            }

            // 計算查詢開始時間
            LocalDateTime startTime = LocalDateTime.now().minusDays(request.getDaysLimit());

            // 構建分頁參數
            Sort sort = buildSort(request.getSortBy(), request.getSortOrder());
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

            // 執行查詢
            Page<Post> postPage;
            if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
                postPage = postRepository.findPostsWithKeyword(
                        request.getKeyword().trim(), 
                        startTime, 
                        request.getPostStatus(), 
                        pageable);
            } else {
                postPage = postRepository.findPostsWithinDays(
                        startTime, 
                        request.getPostStatus(), 
                        pageable);
            }

            // 轉換為響應DTO
            List<PostResponse> postResponses = convertToPostResponses(postPage.getContent(), currentUserId);

            // 構建分頁響應
            PageResponse<PostResponse> pageResponse = new PageResponse<>();
            pageResponse.setContent(postResponses);
            pageResponse.setPage(postPage.getNumber());
            pageResponse.setSize(postPage.getSize());
            pageResponse.setTotalElements(postPage.getTotalElements());
            pageResponse.setTotalPages(postPage.getTotalPages());
            pageResponse.setFirst(postPage.isFirst());
            pageResponse.setLast(postPage.isLast());

            return pageResponse;

        } catch (Exception e) {
            log.error("查詢留言清單失敗: {}", e.getMessage(), e);
            throw new BusinessException("查詢留言清單失敗: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> toggleLike(LikeToggleRequest request) {
        try {
            // 檢查留言是否存在
            postRepository.findById(request.getPostId())
                    .orElseThrow(() -> new BusinessException("留言不存在"));

            // 查詢是否已按讚
            Optional<PostLike> existingLike = postLikeRepository
                    .findByPostIdAndUserId(request.getPostId(), request.getUserId());

            boolean isLiked;
            if (existingLike.isPresent()) {
                // 已按讚，取消按讚
                postLikeRepository.delete(existingLike.get());
                isLiked = false;
            } else {
                // 未按讚,新增按讚
                PostLike newLike = new PostLike();
                // 移除手動設定 ID,讓 @GeneratedValue 自動產生
                newLike.setPostId(request.getPostId());
                newLike.setUserId(request.getUserId());
                postLikeRepository.save(newLike);
                isLiked = true;
            }

            // 統計當前按讚數
            long likeCount = postLikeRepository.countByPostId(request.getPostId());

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", isLiked ? "按讚成功" : "取消按讚成功");
            result.put("isLiked", isLiked);
            result.put("likeCount", likeCount);

            return result;

        } catch (Exception e) {
            log.error("切換按讚狀態失敗: {}", e.getMessage(), e);
            throw new BusinessException("切換按讚狀態失敗: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> createReply(PostReplyRequest request) {
        try {
            // 檢查留言是否存在且可回覆
            Post post = postRepository.findById(request.getPostId())
                    .orElseThrow(() -> new BusinessException("留言不存在"));

            if (post.getPostStatus() == 2) {
                throw new BusinessException("此留言已關閉回覆功能");
            }

            // 創建回覆實體
            PostReply reply = new PostReply();
            // 移除手動設定 ID,讓 @GeneratedValue 自動產生
            reply.setPostId(request.getPostId());
            reply.setUserId(request.getUserId());
            reply.setUserName(request.getUserName());
            reply.setContent(request.getContent());

            postReplyRepository.save(reply);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "回覆成功");
            result.put("replyId", reply.getReplyId());

            return result;

        } catch (Exception e) {
            log.error("新增回覆失敗: {}", e.getMessage(), e);
            throw new BusinessException("新增回覆失敗: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> closeReply(CloseReplyRequest request) {
        try {
            // 查詢留言
            Post post = postRepository.findById(request.getPostId())
                    .orElseThrow(() -> new BusinessException("留言不存在"));

            // 驗證權限（只有留言作者或管理員可以關閉回覆）
            if (!post.getUserId().equals(request.getUserId())) {
                // 這裡可以加入管理員權限驗證
                throw new BusinessException("無權限關閉此留言的回覆功能");
            }

            // 更新留言狀態為關閉回覆
            post.setPostStatus((byte) 2);
            postRepository.save(post);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "留言回覆功能已關閉");

            return result;

        } catch (Exception e) {
            log.error("關閉留言回覆功能失敗: {}", e.getMessage(), e);
            throw new BusinessException("關閉留言回覆功能失敗: " + e.getMessage());
        }
    }

    /**
     * 構建排序條件
     */
    private Sort buildSort(String sortBy, String sortOrder) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortOrder) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;

        if ("likeCount".equals(sortBy)) {
            // 如果按按讚數排序，需要自定義查詢，這裡先按創建時間排序
            return Sort.by(direction, "createTime");
        } else {
            return Sort.by(direction, sortBy);
        }
    }

    /**
     * 轉換為PostResponse列表
     */
    private List<PostResponse> convertToPostResponses(List<Post> posts, Long currentUserId) {
        if (posts.isEmpty()) {
            return new ArrayList<>();
        }

        // 提取所有留言ID
        List<Long> postIds = posts.stream()
                .map(Post::getPostId)
                .collect(Collectors.toList());

        // 批量查詢按讚數
        Map<Long, Long> likeCountMap = postLikeRepository.countLikesByPostIds(postIds)
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));

        // 批量查詢回覆數
        Map<Long, Long> replyCountMap = postReplyRepository.countRepliesByPostIds(postIds)
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));

        // 查詢當前用戶的按讚狀態
        Set<Long> likedPostIds = new HashSet<>();
        if (currentUserId != null) {
            likedPostIds = new HashSet<>(postLikeRepository.findLikedPostIdsByUser(postIds, currentUserId));
        }

        // 轉換為響應DTO
        List<PostResponse> responses = new ArrayList<>();
        for (Post post : posts) {
            PostResponse response = new PostResponse();
            response.setPostId(post.getPostId());
            response.setUserId(post.getUserId());
            response.setUserName(post.getUserName());
            response.setPostContent(post.getPostContent());
            response.setPostStatus(post.getPostStatus());
            response.setCreateTime(post.getCreateTime());
            response.setUpdateTime(post.getUpdateTime());
            response.setLikeCount(likeCountMap.getOrDefault(post.getPostId(), 0L));
            response.setIsLiked(likedPostIds.contains(post.getPostId()));
            response.setReplyCount(replyCountMap.getOrDefault(post.getPostId(), 0L));

            // 查詢回覆列表
            List<PostReply> replies = postReplyRepository.findByPostIdOrderByCreateTimeAsc(post.getPostId());
            List<PostReplyResponse> replyResponses = replies.stream()
                    .map(this::convertToPostReplyResponse)
                    .collect(Collectors.toList());
            response.setReplies(replyResponses);

            responses.add(response);
        }

        return responses;
    }

    /**
     * 轉換為PostReplyResponse
     */
    private PostReplyResponse convertToPostReplyResponse(PostReply reply) {
        PostReplyResponse response = new PostReplyResponse();
        response.setReplyId(reply.getReplyId());
        response.setPostId(reply.getPostId());
        response.setUserId(reply.getUserId());
        response.setUserName(reply.getUserName());
        response.setContent(reply.getContent());
        response.setCreateTime(reply.getCreateTime());
        return response;
    }

    @Override
    public Map<String, Object> getStatistics() {
        try {
            log.info("開始計算論壇統計資料...");
            Map<String, Object> statistics = new HashMap<>();
            
            // 總留言數
            long totalComments = postRepository.count();
            statistics.put("totalComments", totalComments);
            log.info("totalComments: {}", totalComments);
            
            // 總回覆數
            long totalReplies = postReplyRepository.count();
            statistics.put("totalReplies", totalReplies);
            log.info("totalReplies: {}", totalReplies);
            
            // 總點讚數
            long totalLikes = postLikeRepository.count();
            statistics.put("totalLikes", totalLikes);
            log.info("totalLikes: {}", totalLikes);
            
            // 狀態統計
            List<Post> allPosts = postRepository.findAll();
            Map<String, Long> statusStatistics = new HashMap<>();
            statusStatistics.put("可留言", allPosts.stream().filter(p -> p.getPostStatus() == 0).count());
            statusStatistics.put("隱藏", allPosts.stream().filter(p -> p.getPostStatus() == 1).count());
            statusStatistics.put("關閉回覆", allPosts.stream().filter(p -> p.getPostStatus() == 2).count());
            statistics.put("statusStatistics", statusStatistics);
            
            // 直接提取狀態數量便於前端使用
            long normalPosts = statusStatistics.get("可留言");
            long hiddenPosts = statusStatistics.get("隱藏");
            long closedPosts = statusStatistics.get("關閉回覆");
            statistics.put("normalPosts", normalPosts);
            statistics.put("hiddenPosts", hiddenPosts);
            statistics.put("closedPosts", closedPosts);
            log.info("statusStats - normal: {}, hidden: {}, closed: {}", normalPosts, hiddenPosts, closedPosts);
            
            // 今日留言數
            LocalDate today = LocalDate.now();
            long todayPosts = allPosts.stream()
                    .filter(p -> p.getCreateTime() != null && p.getCreateTime().toLocalDate().equals(today))
                    .count();
            statistics.put("todayPosts", todayPosts);
            log.info("todayPosts: {}", todayPosts);
            
            // 最近7天留言數
            LocalDate sevenDaysAgo = today.minusDays(7);
            long recentSevenDaysPosts = allPosts.stream()
                    .filter(p -> p.getCreateTime() != null && 
                                 !p.getCreateTime().toLocalDate().isBefore(sevenDaysAgo))
                    .count();
            statistics.put("recentSevenDaysPosts", recentSevenDaysPosts);
            log.info("recentSevenDaysPosts: {}", recentSevenDaysPosts);
            
            // 活躍用戶數(有留言的用戶)
            long activeUsers = allPosts.stream()
                    .map(Post::getUserId)
                    .distinct()
                    .count();
            statistics.put("activeUsers", activeUsers);
            log.info("activeUsers: {}", activeUsers);
            
            statistics.put("timestamp", LocalDateTime.now());
            log.info("論壇統計計算完成");
            
            return statistics;
        } catch (Exception e) {
            log.error("獲取統計資料失敗: {}", e.getMessage(), e);
            throw new BusinessException("獲取統計資料失敗: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getMyPosts(Long userId, int page, int size) {
        try {
            // 暫時使用現有的查詢方法
            PostQueryRequest queryRequest = new PostQueryRequest();
            queryRequest.setPage(page);
            queryRequest.setSize(size);
            queryRequest.setSortBy("createTime");
            queryRequest.setSortOrder("desc");
            
            // 使用現有的 getPosts 方法，但只返回指定用戶的留言
            // 這需要在 PostRepository 中實現 findByUserId，暫時返回空列表
            Map<String, Object> result = new HashMap<>();
            result.put("content", new ArrayList<>());
            result.put("totalElements", 0);
            result.put("totalPages", 0);
            result.put("number", page);
            result.put("size", size);
            
            return result;
        } catch (Exception e) {
            log.error("獲取我的留言失敗: {}", e.getMessage(), e);
            throw new BusinessException("獲取我的留言失敗: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> reportPost(Long postId, Long reporterId, String reason) {
        try {
            // 檢查留言是否存在
            postRepository.findById(postId)
                    .orElseThrow(() -> new BusinessException("留言不存在"));
            
            // 檢查是否已經舉報過
            // 這裡需要創建舉報表和Repository，暫時簡化處理
            log.info("User {} reported post {} with reason: {}", reporterId, postId, reason);
            
            Map<String, Object> result = new HashMap<>();
            result.put("reportId", snowflakeIdGenerator.nextId());
            result.put("postId", postId);
            result.put("reason", reason);
            result.put("reportTime", LocalDateTime.now());
            
            return result;
        } catch (Exception e) {
            log.error("舉報留言失敗: {}", e.getMessage(), e);
            throw new BusinessException("舉報留言失敗: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> deletePost(Long postId, Long adminUserId) {
        try {
            // 檢查留言是否存在
            postRepository.findById(postId)
                    .orElseThrow(() -> new BusinessException("留言不存在"));
            
            // 暫時不刪除相關記錄，只刪除主留言
            // postLikeRepository.deleteByPostId(postId); // 需要在 Repository 中實現
            
            // postReplyRepository.deleteByPostId(postId); // 需要在 Repository 中實現
            
            // 刪除留言
            postRepository.deleteById(postId);
            
            log.info("Admin {} deleted post {}", adminUserId, postId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("postId", postId);
            result.put("deletedAt", LocalDateTime.now());
            
            return result;
        } catch (Exception e) {
            log.error("刪除留言失敗: {}", e.getMessage(), e);
            throw new BusinessException("刪除留言失敗: " + e.getMessage());
        }
    }
}

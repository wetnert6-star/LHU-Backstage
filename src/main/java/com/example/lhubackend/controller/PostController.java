package com.example.lhubackend.controller;

import com.example.lhubackend.dto.*;
import com.example.lhubackend.exception.BusinessException;
import com.example.lhubackend.service.PostService;
import com.example.lhubackend.util.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 留言控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Tag(name = "留言管理", description = "留言板相關API")
@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN', 'USER')")
public class PostController {

    private final PostService postService;
    private final JwtTokenUtil jwtTokenUtil;

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "獲取統計資料", description = "管理員專用，獲取留言板統計資料")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> stats = postService.getStatistics();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (BusinessException e) {
            log.error("獲取統計資料失敗: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            log.error("獲取統計資料系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @DeleteMapping("/{postId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "刪除留言", description = "管理員刪除指定留言")
    public ResponseEntity<Map<String, Object>> deletePost(@PathVariable Long postId,
                                                          @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            Long adminUserId = null;
            try {
                if (authorization != null && authorization.startsWith("Bearer ")) {
                    String token = authorization.substring(7);
                    if (jwtTokenUtil.validateToken(token)) {
                        adminUserId = jwtTokenUtil.getUserIdFromToken(token);
                    }
                }
            } catch (Exception ex) {
                log.debug("無法從 Token 解析管理員ID: {}", ex.getMessage());
            }

            Map<String, Object> result = postService.deletePost(postId, adminUserId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);
            return ResponseEntity.ok(response);
        } catch (BusinessException e) {
            log.error("刪除留言失敗: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            log.error("刪除留言系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @PostMapping
    @Operation(summary = "創建新留言", description = "用戶發表新留言")
    public ResponseEntity<Map<String, Object>> createPost(@Valid @RequestBody PostRequest request) {
        try {
            Map<String, Object> result = postService.createPost(request);
            return ResponseEntity.ok(result);
        } catch (BusinessException e) {
            log.error("發表留言失敗: {}", e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        } catch (Exception e) {
            log.error("發表留言系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }

    @PostMapping("/update")
    @Operation(summary = "更新留言", description = "更新已發表的留言內容或狀態")
    public ResponseEntity<Map<String, Object>> updatePost(@Valid @RequestBody PostRequest request) {
        try {
            if (request.getPostId() == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "留言ID不能為空");
                return ResponseEntity.badRequest().body(errorResult);
            }

            Map<String, Object> result = postService.updatePost(request);
            return ResponseEntity.ok(result);
        } catch (BusinessException e) {
            log.error("更新留言失敗: {}", e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        } catch (Exception e) {
            log.error("更新留言系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }

    @PostMapping("/getPosts")
    @Operation(summary = "取得留言清單", description = "支援分頁、排序、搜尋的留言查詢")
    public ResponseEntity<Map<String, Object>> getPosts(
            @RequestBody PostQueryRequest request,
            @RequestHeader(value = "User-Id", required = false) Long currentUserId) {
        try {
            // 設置默認值
            if (request.getPage() == null || request.getPage() < 0) {
                request.setPage(0);
            }
            if (request.getSize() == null || request.getSize() <= 0) {
                request.setSize(10);
            }
            if (request.getDaysLimit() == null || request.getDaysLimit() <= 0) {
                request.setDaysLimit(30);
            }
            if (request.getSortBy() == null) {
                request.setSortBy("createTime");
            }
            if (request.getSortOrder() == null) {
                request.setSortOrder("desc");
            }

            PageResponse<PostResponse> result = postService.getPosts(request, currentUserId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);
            
            return ResponseEntity.ok(response);
        } catch (BusinessException e) {
            log.error("查詢留言清單失敗: {}", e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        } catch (Exception e) {
            log.error("查詢留言清單系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }

    @PostMapping("/toggleLike")
    @Operation(summary = "切換按讚狀態", description = "對留言進行按讚或取消按讚")
    public ResponseEntity<Map<String, Object>> toggleLike(@Valid @RequestBody LikeToggleRequest request) {
        try {
            if (request.getPostId() == null || request.getUserId() == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "留言ID和用戶ID不能為空");
                return ResponseEntity.badRequest().body(errorResult);
            }

            Map<String, Object> result = postService.toggleLike(request);
            return ResponseEntity.ok(result);
        } catch (BusinessException e) {
            log.error("切換按讚狀態失敗: {}", e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        } catch (Exception e) {
            log.error("切換按讚狀態系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }

    @PostMapping("/createReply")
    @Operation(summary = "新增回覆", description = "對留言進行回覆")
    public ResponseEntity<Map<String, Object>> createReply(@Valid @RequestBody PostReplyRequest request) {
        try {
            Map<String, Object> result = postService.createReply(request);
            return ResponseEntity.ok(result);
        } catch (BusinessException e) {
            log.error("新增回覆失敗: {}", e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        } catch (Exception e) {
            log.error("新增回覆系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }

    @PostMapping("/closeApply")
    @Operation(summary = "關閉留言回覆功能", description = "關閉指定留言的回覆功能")
    public ResponseEntity<Map<String, Object>> closeReply(@Valid @RequestBody CloseReplyRequest request) {
        try {
            if (request.getPostId() == null || request.getUserId() == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "留言ID和用戶ID不能為空");
                return ResponseEntity.badRequest().body(errorResult);
            }

            Map<String, Object> result = postService.closeReply(request);
            return ResponseEntity.ok(result);
        } catch (BusinessException e) {
            log.error("關閉留言回覆功能失敗: {}", e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        } catch (Exception e) {
            log.error("關閉留言回覆功能系統錯誤: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系統錯誤，請稍後再試");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
}

package com.example.lhubackend.controller;

import com.example.lhubackend.dto.CreatePollRequest;
import com.example.lhubackend.dto.PollResponse;
import com.example.lhubackend.dto.VoteRequest;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.entity.Poll;
import com.example.lhubackend.util.JwtTokenUtil;
import com.example.lhubackend.service.PollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 投票系統 Controller
 */
@RestController
@RequestMapping("/api/polls")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "投票系統", description = "投票管理相關 API")
public class PollController {

    private final PollService pollService;
    private final JwtTokenUtil jwtTokenUtil;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "創建投票", description = "創建新的投票活動（需要登入）")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "投票創建成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "請求參數錯誤"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授權"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "權限不足，需要登入")
    })
    public ResponseEntity<ApiResponse<PollResponse>> createPoll(
            @Valid @RequestBody CreatePollRequest request,
            HttpServletRequest httpRequest) {
        
        Long userId = getCurrentUserId(httpRequest);
        log.info("用戶 {} 創建投票: {}", userId, request.getTitle());
        
        PollResponse response = pollService.createPoll(request, userId);
        return ResponseEntity.ok(ApiResponse.success("投票創建成功", response));
    }

    @GetMapping
    @Operation(summary = "獲取投票列表", description = "獲取投票列表，支援分頁和篩選")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "請求參數錯誤")
    })
    public ResponseEntity<ApiResponse<Page<PollResponse>>> getPolls(
            @Parameter(description = "投票狀態") @RequestParam(required = false) Poll.PollStatus status,
            @Parameter(description = "投票類型") @RequestParam(required = false) Poll.PollType type,
            @Parameter(description = "頁碼，從0開始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁大小") @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserIdOptional(httpRequest);
        log.info("查詢投票列表: status={}, type={}, page={}, size={}", status, type, page, size);
        
        Page<PollResponse> polls = pollService.getPolls(status, type, page, size, userId);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", polls));
    }

    @GetMapping("/{pollId:\\d+}")
    @Operation(summary = "獲取投票詳情", description = "根據ID獲取投票詳細資訊")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "投票不存在")
    })
    public ResponseEntity<ApiResponse<PollResponse>> getPollById(
            @Parameter(description = "投票ID") @PathVariable Long pollId,
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserIdOptional(httpRequest);
        log.info("查詢投票詳情: pollId={}", pollId);
        
        PollResponse poll = pollService.getPollById(pollId, userId);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", poll));
    }

    @PostMapping("/vote")
    @Operation(summary = "進行投票", description = "對指定投票進行投票（支援登入用戶和匿名投票）")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "投票成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "投票失敗（重複投票、投票已結束等）"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "投票或選項不存在")
    })
    public ResponseEntity<ApiResponse<PollResponse>> vote(
            @Valid @RequestBody VoteRequest request,
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserIdOptional(httpRequest);
        String voterIp = getClientIpAddress(httpRequest);
        
        log.info("用戶投票: pollId={}, optionId={}, userId={}, ip={}", 
                request.getPollId(), request.getOptionId(), userId, voterIp);
        
        PollResponse response = pollService.vote(request, userId, voterIp);
        return ResponseEntity.ok(ApiResponse.success("投票成功", response));
    }

    @GetMapping("/{pollId:\\d+}/results")
    @Operation(summary = "獲取投票結果", description = "獲取投票的統計結果")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "投票不存在")
    })
    public ResponseEntity<ApiResponse<PollResponse>> getPollResults(
            @Parameter(description = "投票ID") @PathVariable Long pollId) {

        log.info("查詢投票結果: pollId={}", pollId);
        
        PollResponse results = pollService.getPollResults(pollId);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", results));
    }

    @PutMapping("/{pollId:\\d+}/status")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "更新投票狀態", description = "更新投票的狀態（僅管理員）")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "更新成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "無權限"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "投票不存在")
    })
    public ResponseEntity<ApiResponse<PollResponse>> updatePollStatus(
            @Parameter(description = "投票ID") @PathVariable Long pollId,
            @Parameter(description = "新狀態") @RequestParam Poll.PollStatus status,
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserId(httpRequest);
        log.info("更新投票狀態: pollId={}, status={}, userId={}", pollId, status, userId);
        
        PollResponse response = pollService.updatePollStatus(pollId, status, userId);
        return ResponseEntity.ok(ApiResponse.success("狀態更新成功", response));
    }

    @DeleteMapping("/{pollId:\\d+}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "刪除投票", description = "刪除指定的投票（僅管理員）")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "刪除成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "無權限"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "投票不存在")
    })
    public ResponseEntity<ApiResponse<Void>> deletePoll(
            @Parameter(description = "投票ID") @PathVariable Long pollId,
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserId(httpRequest);
        log.info("刪除投票: pollId={}, userId={}", pollId, userId);
        
        pollService.deletePoll(pollId, userId);
        return ResponseEntity.ok(ApiResponse.success("投票刪除成功"));
    }

    @GetMapping("/active")
    @Operation(summary = "獲取進行中的投票", description = "獲取所有進行中的投票")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功")
    })
    public ResponseEntity<ApiResponse<List<PollResponse>>> getActivePolls(
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserIdOptional(httpRequest);
        log.info("查詢進行中的投票");
        
        List<PollResponse> polls = pollService.getActivePolls(userId);
        return ResponseEntity.ok(ApiResponse.success("查詢成功", polls));
    }

    @GetMapping("/my-votes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    @Operation(summary = "獲取我的投票記錄", description = "獲取當前用戶的投票記錄")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授權")
    })
    public ResponseEntity<ApiResponse<List<com.example.lhubackend.dto.response.VoteResponse>>> getMyVotes(
            HttpServletRequest httpRequest) {

        Long userId = getCurrentUserId(httpRequest);
        log.info("查詢用戶投票記錄: userId={}", userId);
        
        List<com.example.lhubackend.entity.Vote> votes = pollService.getUserVotes(userId);
        
        // 轉換為 DTO 避免序列化問題
        List<com.example.lhubackend.dto.response.VoteResponse> voteResponses = votes.stream()
                .map(com.example.lhubackend.dto.response.VoteResponse::fromEntity)
                .collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("查詢成功", voteResponses));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "獲取投票統計", description = "獲取投票系統統計資料（管理員專用）")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "權限不足")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPollStatistics() {
        log.info("查詢投票統計資料");
        
        Map<String, Object> statistics = pollService.getPollStatistics();
        return ResponseEntity.ok(ApiResponse.success("查詢成功", statistics));
    }

    /**
     * 獲取當前用戶ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = resolveToken(request);
        if (token != null && jwtTokenUtil.validateToken(token)) {
            return jwtTokenUtil.getUserIdFromToken(token);
        }
        throw new RuntimeException("無效的認證令牌");
    }

    /**
     * 獲取當前用戶ID（可選）
     */
    private Long getCurrentUserIdOptional(HttpServletRequest request) {
        try {
            String token = resolveToken(request);
            if (token != null && jwtTokenUtil.validateToken(token)) {
                return jwtTokenUtil.getUserIdFromToken(token);
            }
        } catch (Exception e) {
            log.debug("無法獲取用戶ID: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 從請求中解析 JWT Token
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 獲取客戶端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}

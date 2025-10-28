package com.example.lhubackend.controller;

import com.example.lhubackend.dto.request.RepairRequest;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.RepairResponse;
import com.example.lhubackend.entity.Repair;
import com.example.lhubackend.service.RepairService;
import com.example.lhubackend.util.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/repairs")
@RequiredArgsConstructor
@Tag(name = "報修系統管理", description = "報修申請與管理相關API")
@CrossOrigin(originPatterns = {"http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8087", "http://127.0.0.1:8087"}, allowedHeaders = "*", allowCredentials = "true")
public class RepairController {
    
    private final RepairService repairService;
    private final JwtTokenUtil jwtTokenUtil;
    
    /**
     * 建立新的報修單
     */
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "提交報修申請", description = "建立新的報修單，需要JWT認證")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "報修單建立成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "請求參數錯誤"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未認證")
    })
    public ResponseEntity<ApiResponse<RepairResponse>> createRepair(
            @Valid @RequestBody RepairRequest request,
            @Parameter(description = "JWT授權標頭", required = true) 
            @RequestHeader(value = "Authorization") String authHeader) {
        try {
            // 提取使用者資訊
            String token = authHeader.substring(7); // 移除 "Bearer "
            String username = jwtTokenUtil.getUsernameFromToken(token);
            String studentId = jwtTokenUtil.getStudentIdFromToken(token);
            
            // 優先使用學號，如果沒有學號則使用使用者名稱
            String createdBy = (studentId != null && !studentId.trim().isEmpty()) ? studentId : username;
            
            RepairResponse response = repairService.createRepair(request, createdBy);
            
            log.info("Repair created successfully with ID: {} by user: {}", 
                    response.getRepairId(), createdBy);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "報修申請提交成功", 
                    response
            ));
            
        } catch (IllegalArgumentException e) {
            log.error("Invalid repair request", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to create repair", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("建立報修單失敗，請稍後再試"));
        }
    }
    
    /**
     * 根據ID查詢報修單
     */
    @GetMapping("/{repairId}")
    @Operation(summary = "查詢單一報修單", description = "根據報修單ID查詢詳細資訊")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "報修單不存在")
    })
    public ResponseEntity<ApiResponse<RepairResponse>> getRepairById(
            @Parameter(description = "報修單ID", required = true) @PathVariable Long repairId) {
        try {
            RepairResponse response = repairService.getRepairById(repairId);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", response));
        } catch (IllegalArgumentException e) {
            log.error("Repair not found: {}", repairId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to get repair: {}", repairId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢報修單失敗"));
        }
    }
    
    /**
     * 查詢所有報修單 (管理員專用)
     */
    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "管理員獲取所有報修單", description = "管理員權限專用，支援分頁查詢所有報修單")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "權限不足")
    })
    public ResponseEntity<ApiResponse<Object>> getAllRepairsForAdmin(
            @Parameter(description = "頁碼 (從0開始)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁筆數", example = "20") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "排序欄位", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "排序方向", example = "desc") @RequestParam(defaultValue = "desc") String sortDir,
            @Parameter(description = "是否分頁", example = "true") @RequestParam(defaultValue = "true") boolean paginated) {
        try {
            if (!paginated) {
                List<RepairResponse> repairs = repairService.getAllRepairs();
                log.info("Admin fetched {} repairs", repairs.size());
                return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
            }
            
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
                    Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
            
            Page<RepairResponse> repairPage = repairService.getAllRepairs(pageable);
            log.info("Admin fetched page {} of repairs, total elements: {}", page, repairPage.getTotalElements());
            return ResponseEntity.ok(ApiResponse.success("查詢成功", repairPage));
            
        } catch (Exception e) {
            log.error("Failed to get all repairs for admin", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢報修單失敗"));
        }
    }

    /**
     * 查詢我的報修單 (用戶專用)
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "獲取我的報修記錄", description = "查詢當前用戶提交的所有報修單")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授權"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "無法獲取用戶資訊")
    })
    public ResponseEntity<ApiResponse<List<RepairResponse>>> getMyRepairs(
            @Parameter(description = "JWT授權標頭", required = true) @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String studentId = jwtTokenUtil.getStudentIdFromToken(token);
            
            if (studentId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者資訊"));
            }

            List<RepairResponse> repairs = repairService.getRepairsByCreatedBy(studentId);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
            
        } catch (Exception e) {
            log.error("Failed to get user repairs", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢報修單失敗"));
        }
    }

    /**
     * 查詢所有報修單 (需要登入權限)
     */
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "查詢報修單列表", description = "查詢報修單，一般用戶只能看到自己的，管理員可以看到全部")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授權")
    })
    public ResponseEntity<ApiResponse<Object>> getAllRepairs(
            @Parameter(description = "頁碼 (從0開始)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁筆數", example = "20") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "排序欄位", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "排序方向", example = "desc") @RequestParam(defaultValue = "desc") String sortDir,
            @Parameter(description = "是否分頁", example = "true") @RequestParam(defaultValue = "true") boolean paginated,
            @Parameter(description = "JWT授權標頭", required = true) @RequestHeader("Authorization") String authHeader) {
        try {
            // 提取用戶資訊
            String token = authHeader.substring(7); // 移除 "Bearer "
            String username = jwtTokenUtil.getUsernameFromToken(token);
            String studentId = jwtTokenUtil.getStudentIdFromToken(token);
            
            // 檢查用戶角色
            boolean isAdmin = jwtTokenUtil.getRoleFromToken(token).equals("ADMIN");
            
            if (isAdmin) {
                // 管理員可以看到所有報修單
                if (!paginated) {
                    List<RepairResponse> repairs = repairService.getAllRepairs();
                    return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
                }
                
                Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
                        Sort.Direction.DESC : Sort.Direction.ASC;
                Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
                
                Page<RepairResponse> repairPage = repairService.getAllRepairs(pageable);
                return ResponseEntity.ok(ApiResponse.success("查詢成功", repairPage));
            } else {
                // 一般用戶只能看到自己的報修單
                List<RepairResponse> userRepairs = repairService.getRepairsByCreatedBy(studentId != null ? studentId : username);
                return ResponseEntity.ok(ApiResponse.success("查詢成功", userRepairs));
            }
            
        } catch (Exception e) {
            log.error("Failed to get repairs for user", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢報修單失敗"));
        }
    }
    
    /**
     * 根據狀態查詢報修單
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "按狀態查詢報修單", description = "根據報修狀態篩選查詢報修單。可用狀態：PENDING(待處理), IN_PROGRESS(處理中), COMPLETED(已完成), CANCELLED(已取消)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "無效的狀態值")
    })
    public ResponseEntity<ApiResponse<List<RepairResponse>>> getRepairsByStatus(
            @Parameter(description = "報修狀態", example = "PENDING", required = true) @PathVariable String status) {
        try {
            Repair.RepairStatus repairStatus = Repair.RepairStatus.valueOf(status.toUpperCase());
            List<RepairResponse> repairs = repairService.getRepairsByStatus(repairStatus);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
        } catch (IllegalArgumentException e) {
            log.error("Invalid status: {}", status, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("無效的狀態值"));
        } catch (Exception e) {
            log.error("Failed to get repairs by status: {}", status, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢報修單失敗"));
        }
    }
    
    /**
     * 管理員更新任意報修單狀態
     */
    @PutMapping("/admin/{repairId}/status")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "管理員更新報修狀態", description = "管理員專用，可更新任意報修單的狀態")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "狀態更新成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "無效的狀態值或報修單ID"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "權限不足")
    })
    public ResponseEntity<ApiResponse<RepairResponse>> updateAnyRepairStatus(
            @Parameter(description = "報修單ID", required = true) @PathVariable Long repairId,
            @Parameter(description = "新狀態", example = "IN_PROGRESS", required = true) @RequestParam String status,
            @Parameter(description = "JWT授權標頭", required = true) @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String studentId = jwtTokenUtil.getStudentIdFromToken(token);
            String updatedBy = studentId != null ? studentId : "admin";
            
            Repair.RepairStatus repairStatus = Repair.RepairStatus.valueOf(status.toUpperCase());
            RepairResponse response = repairService.updateRepairStatus(repairId, repairStatus, updatedBy);
            
            log.info("Admin {} updated repair {} status to {}", updatedBy, repairId, repairStatus);
            return ResponseEntity.ok(ApiResponse.success("狀態更新成功", response));
        } catch (IllegalArgumentException e) {
            log.error("Invalid status or repair ID", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to update repair status", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("更新狀態失敗"));
        }
    }

    /**
     * 更新報修單狀態 (一般方法，建議用戶使用自己的報修更新)
     */
    @PutMapping("/{repairId}/status")
    @Operation(summary = "用戶更新報修狀態", description = "允許用戶或匿名用戶更新報修單狀態")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "狀態更新成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "無效的狀態值或報修單ID")
    })
    public ResponseEntity<ApiResponse<RepairResponse>> updateRepairStatus(
            @Parameter(description = "報修單ID", required = true) @PathVariable Long repairId,
            @Parameter(description = "新狀態", example = "CANCELLED", required = true) @RequestParam String status,
            @Parameter(description = "JWT授權標頭", required = false) @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // 提取使用者資訊
            String updatedBy = "anonymous";
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try {
                    String token = authHeader.substring(7);
                    String studentId = jwtTokenUtil.getStudentIdFromToken(token);
                    if (studentId != null && jwtTokenUtil.validateToken(token)) {
                        updatedBy = studentId;
                    }
                } catch (Exception e) {
                    log.warn("Invalid token provided, using anonymous user", e);
                }
            }
            
            Repair.RepairStatus repairStatus = Repair.RepairStatus.valueOf(status.toUpperCase());
            RepairResponse response = repairService.updateRepairStatus(repairId, repairStatus, updatedBy);
            
            return ResponseEntity.ok(ApiResponse.success("狀態更新成功", response));
        } catch (IllegalArgumentException e) {
            log.error("Invalid status or repair ID", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to update repair status", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("更新狀態失敗"));
        }
    }
    
    /**
     * 搜尋報修單
     */
    @GetMapping("/search")
    @Operation(summary = "搜尋報修單", description = "根據關鍵字搜尋報修單內容")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "搜尋成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "搜尋失敗")
    })
    public ResponseEntity<ApiResponse<List<RepairResponse>>> searchRepairs(
            @Parameter(description = "搜尋關鍵字", example = "電腦故障", required = true) @RequestParam String keyword) {
        try {
            List<RepairResponse> repairs = repairService.searchRepairs(keyword);
            return ResponseEntity.ok(ApiResponse.success("搜尋成功", repairs));
        } catch (Exception e) {
            log.error("Failed to search repairs with keyword: {}", keyword, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("搜尋失敗"));
        }
    }
    
    /**
     * 根據類別查詢報修單
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按類別查詢報修單", description = "根據報修類別篩選查詢報修單")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "查詢失敗")
    })
    public ResponseEntity<ApiResponse<List<RepairResponse>>> getRepairsByCategory(
            @Parameter(description = "報修類別", example = "電腦設備", required = true) @PathVariable String category) {
        try {
            List<RepairResponse> repairs = repairService.getRepairsByCategory(category);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
        } catch (Exception e) {
            log.error("Failed to get repairs by category: {}", category, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢失敗"));
        }
    }
    
    /**
     * 查詢今日報修單
     */
    @GetMapping("/today")
    @Operation(summary = "查詢今日報修單", description = "獲取今天提交的所有報修單")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "查詢今日報修單失敗")
    })
    public ResponseEntity<ApiResponse<List<RepairResponse>>> getTodayRepairs() {
        try {
            List<RepairResponse> repairs = repairService.getTodayRepairs();
            return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
        } catch (Exception e) {
            log.error("Failed to get today's repairs", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢今日報修單失敗"));
        }
    }
    
    /**
     * 根據時間範圍查詢報修單
     */
    @GetMapping("/time-range")
    @Operation(summary = "按時間範圍查詢報修單", description = "根據指定的時間範圍查詢報修單")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查詢成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "查詢失敗")
    })
    public ResponseEntity<ApiResponse<List<RepairResponse>>> getRepairsByTimeRange(
            @Parameter(description = "開始時間", example = "2024-01-01T00:00:00", required = true) 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "結束時間", example = "2024-12-31T23:59:59", required = true) 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            List<RepairResponse> repairs = repairService.getRepairsByTimeRange(startTime, endTime);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", repairs));
        } catch (Exception e) {
            log.error("Failed to get repairs by time range", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢失敗"));
        }
    }
    
    /**
     * 刪除報修單
     */
    @DeleteMapping("/{repairId}")
    @Operation(summary = "刪除報修單", description = "根據ID刪除指定的報修單")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "刪除成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "報修單不存在或刪除失敗")
    })
    public ResponseEntity<ApiResponse<Void>> deleteRepair(
            @Parameter(description = "報修單ID", required = true) @PathVariable Long repairId) {
        try {
            repairService.deleteRepair(repairId);
            return ResponseEntity.ok(ApiResponse.success("刪除成功", null));
        } catch (IllegalArgumentException e) {
            log.error("Repair not found for deletion: {}", repairId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to delete repair: {}", repairId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("刪除失敗"));
        }
    }

    /**
     * 獲取統計資料
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "獲取統計資料", description = "管理員專用，獲取報修系統統計資料")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "統計資料獲取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "權限不足")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        try {
            // 獲取所有報修記錄進行統計
            List<RepairResponse> allRepairs = repairService.getAllRepairs();
            
            // 統計各狀態數量
            long totalRepairs = allRepairs.size();
            long pendingCount = allRepairs.stream()
                    .filter(r -> "PENDING".equals(r.getStatus()))
                    .count();
            long inProgressCount = allRepairs.stream()
                    .filter(r -> "IN_PROGRESS".equals(r.getStatus()))
                    .count();
            long completedCount = allRepairs.stream()
                    .filter(r -> "COMPLETED".equals(r.getStatus()))
                    .count();
            long cancelledCount = allRepairs.stream()
                    .filter(r -> "CANCELLED".equals(r.getStatus()))
                    .count();
            
            // 統計分類分布
            Map<String, Long> categoryStats = allRepairs.stream()
                    .filter(r -> r.getCategory() != null && !r.getCategory().isEmpty())
                    .collect(java.util.stream.Collectors.groupingBy(
                            RepairResponse::getCategory,
                            java.util.stream.Collectors.counting()
                    ));
            
            // 統計今日新增
            java.time.LocalDate today = java.time.LocalDate.now();
            long todayCount = allRepairs.stream()
                    .filter(r -> r.getCreatedAt() != null)
                    .filter(r -> r.getCreatedAt().toLocalDate().equals(today))
                    .count();
            
            // 統計近7天趨勢
            java.time.LocalDate sevenDaysAgo = today.minusDays(7);
            long recentCount = allRepairs.stream()
                    .filter(r -> r.getCreatedAt() != null)
                    .filter(r -> !r.getCreatedAt().toLocalDate().isBefore(sevenDaysAgo))
                    .count();
            
            Map<String, Object> statistics = new java.util.HashMap<>();
            statistics.put("totalRepairs", totalRepairs);
            statistics.put("pendingCount", pendingCount);
            statistics.put("inProgressCount", inProgressCount);
            statistics.put("completedCount", completedCount);
            statistics.put("cancelledCount", cancelledCount);
            statistics.put("todayCount", todayCount);
            statistics.put("recentSevenDaysCount", recentCount);
            statistics.put("categoryStatistics", categoryStats);
            statistics.put("timestamp", java.time.LocalDateTime.now().toString());
            
            log.info("Admin requested repair statistics - Total: {}, Pending: {}, InProgress: {}, Completed: {}", 
                     totalRepairs, pendingCount, inProgressCount, completedCount);
            return ResponseEntity.ok(ApiResponse.success("統計資料獲取成功", statistics));
            
        } catch (Exception e) {
            log.error("Failed to get repair statistics", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("獲取統計資料失敗: " + e.getMessage()));
        }
    }
}

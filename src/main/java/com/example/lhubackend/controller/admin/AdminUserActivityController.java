package com.example.lhubackend.controller.admin;

import com.example.lhubackend.dto.admin.UserActivityResponse;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.service.admin.UserActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Tag(name = "管理端-使用者活動整合", description = "查詢使用者在系統內的所有活動紀錄")
public class AdminUserActivityController {

    private final UserActivityService userActivityService;

    @GetMapping("/{userId}/activity")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'CAMPUS_ADMIN', 'DEPARTMENT_ADMIN', 'ADMIN')")
    @Operation(summary = "取得使用者活動整合資料")
    public ResponseEntity<ApiResponse<UserActivityResponse>> getUserActivity(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            UserActivityResponse data = userActivityService.getUserActivity(userId, Math.max(1, Math.min(limit, 100)));
            return ResponseEntity.ok(ApiResponse.success("查詢成功", data));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("系統錯誤，請稍後再試"));
        }
    }
}

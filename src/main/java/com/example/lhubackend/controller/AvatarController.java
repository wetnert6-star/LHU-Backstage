package com.example.lhubackend.controller;

import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.AvatarResponse;
import com.example.lhubackend.service.UserAvatarService;
import com.example.lhubackend.util.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

/**
 * 使用者頭像控制器
 * 基於參考檔案建立
 */
@Slf4j
@RestController
@RequestMapping("/api/avatar")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = {"http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8087", "http://127.0.0.1:8087"}, allowedHeaders = "*", allowCredentials = "true")
@Tag(name = "頭像管理", description = "使用者頭像上傳、獲取、刪除相關 API")
@SecurityRequirement(name = "bearerAuth")
public class AvatarController {

    private final UserAvatarService userAvatarService;
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * 更新使用者頭像
     */
    @Operation(summary = "上傳頭像", description = "上傳並更新使用者頭像圖片")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "頭像上傳成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "參數錯誤或上傳失敗"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "系統內部錯誤")
    })
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<String>> uploadAvatar(
            @Parameter(description = "頭像圖片檔案", required = true) 
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "JWT 認證 token") 
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // 從 JWT token 中獲取使用者帳號
            String userAccount = getUserAccountFromToken(authHeader);
            if (userAccount == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("未提供有效的認證 token"));
            }

            String fileName = userAvatarService.updateAvatar(userAccount, file);
            if (fileName != null) {
                log.info("頭像上傳成功 - 使用者: {}, 檔案: {}", userAccount, fileName);
                return ResponseEntity.ok(ApiResponse.success("頭像上傳成功", fileName));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("頭像上傳失敗"));
            }

        } catch (IllegalArgumentException e) {
            log.error("頭像上傳參數錯誤", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("頭像上傳失敗", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("頭像上傳失敗：" + e.getMessage()));
        }
    }

    /**
     * 獲取使用者頭像
     */
    @Operation(summary = "獲取當前使用者頭像", description = "根據 JWT token 獲取當前使用者的頭像")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "頭像獲取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "認證失敗"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "系統內部錯誤")
    })
    @GetMapping
    public ResponseEntity<ApiResponse<AvatarResponse>> getAvatar(
            @Parameter(description = "JWT 認證 token") 
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // 從 JWT token 中獲取使用者帳號
            String userAccount = getUserAccountFromToken(authHeader);
            if (userAccount == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("未提供有效的認證 token"));
            }

            AvatarResponse avatar = userAvatarService.getAvatar(userAccount);
            return ResponseEntity.ok(ApiResponse.success("頭像獲取成功", avatar));

        } catch (Exception e) {
            log.error("頭像獲取失敗", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("頭像獲取失敗：" + e.getMessage()));
        }
    }

    /**
     * 獲取指定使用者的頭像
     */
    @Operation(summary = "根據使用者名稱獲取頭像", description = "根據使用者名稱獲取指定使用者的頭像")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "頭像獲取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "系統內部錯誤")
    })
    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<AvatarResponse>> getAvatarByUsername(
            @Parameter(description = "使用者名稱", required = true, example = "admin") 
            @PathVariable String username) {
        try {
            AvatarResponse avatar = userAvatarService.getAvatar(username);
            return ResponseEntity.ok(ApiResponse.success("頭像獲取成功", avatar));

        } catch (Exception e) {
            log.error("頭像獲取失敗 - 使用者: {}", username, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("頭像獲取失敗：" + e.getMessage()));
        }
    }

    /**
     * 批量獲取使用者頭像
     */
    @Operation(summary = "批量獲取使用者頭像", description = "根據使用者 ID 列表批量獲取使用者頭像")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "批量頭像獲取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "系統內部錯誤")
    })
    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<Map<Long, String>>> getAvatarsByUserIds(
            @Parameter(description = "使用者 ID 集合", required = true) 
            @RequestBody Set<Long> userIds) {
        try {
            Map<Long, String> avatars = userAvatarService.getAvatarsByUserIds(userIds);
            return ResponseEntity.ok(ApiResponse.success("批量頭像獲取成功", avatars));

        } catch (Exception e) {
            log.error("批量頭像獲取失敗", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("批量頭像獲取失敗：" + e.getMessage()));
        }
    }

    /**
     * 刪除使用者頭像
     */
    @Operation(summary = "刪除使用者頭像", description = "刪除當前使用者的頭像")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "頭像刪除成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "認證失敗或刪除失敗"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "系統內部錯誤")
    })
    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> deleteAvatar(
            @Parameter(description = "JWT 認證 token") 
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // 從 JWT token 中獲取使用者帳號
            String userAccount = getUserAccountFromToken(authHeader);
            if (userAccount == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("未提供有效的認證 token"));
            }

            boolean deleted = userAvatarService.deleteAvatar(userAccount);
            if (deleted) {
                log.info("頭像刪除成功 - 使用者: {}", userAccount);
                return ResponseEntity.ok(ApiResponse.success("頭像刪除成功", null));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("頭像刪除失敗"));
            }

        } catch (Exception e) {
            log.error("頭像刪除失敗", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("頭像刪除失敗：" + e.getMessage()));
        }
    }

    /**
     * 從 JWT token 中獲取使用者帳號
     */
    private String getUserAccountFromToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                String username = jwtTokenUtil.getUsernameFromToken(token);
                if (username != null && jwtTokenUtil.validateToken(token)) {
                    return username;
                }
            } catch (Exception e) {
                log.warn("無效的 JWT token", e);
            }
        }
        return null;
    }
}

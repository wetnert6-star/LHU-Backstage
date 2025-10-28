package com.example.lhubackend.controller;

import com.example.lhubackend.dto.request.CreateOrderRequest;
import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.dto.response.OrderResponse;
import com.example.lhubackend.entity.Order;
import com.example.lhubackend.service.OrderService;
import com.example.lhubackend.util.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowedHeaders = "*", allowCredentials = "true")
@Tag(name = "Order Management", description = "訂單管理 API")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class OrderController {

    private final OrderService orderService;
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * 建立新訂單
     */
    @PostMapping
    @Operation(summary = "建立新訂單", description = "建立新的圖書訂單")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateOrderRequest request) {
        try {
            String token = authHeader.substring(7); // 移除 "Bearer " 前綴
            String username = jwtTokenUtil.getUsernameFromToken(token);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            OrderResponse orderResponse = orderService.createOrder(userId, request);
            
            log.info("Order created successfully by user: {} (ID: {}), order ID: {}", 
                    username, userId, orderResponse.getOrderId());
            
            return ResponseEntity.ok(ApiResponse.success("訂單建立成功", orderResponse));
        } catch (Exception e) {
            log.error("Failed to create order", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("訂單建立失敗: " + e.getMessage()));
        }
    }

    /**
     * 查詢使用者的所有訂單
     */
    @GetMapping
    @Operation(summary = "查詢訂單列表", description = "查詢當前使用者的所有訂單")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders(
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "訂單狀態過濾") @RequestParam(required = false) String status) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            List<OrderResponse> orders;
            
            if (status != null && !status.isEmpty()) {
                try {
                    Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                    orders = orderService.getOrdersByStatus(userId, orderStatus);
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("無效的訂單狀態: " + status));
                }
            } else {
                orders = orderService.getOrdersByUserId(userId);
            }

            return ResponseEntity.ok(ApiResponse.success("查詢成功", orders));
        } catch (Exception e) {
            log.error("Failed to fetch orders", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 管理員查詢所有訂單
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理員查詢所有訂單", description = "管理員專用：查詢系統中所有的訂單")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrdersForAdmin(
            @Parameter(description = "訂單狀態過濾") @RequestParam(required = false) String status) {
        try {
            List<OrderResponse> orders;
            
            if (status != null && !status.isEmpty()) {
                try {
                    Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                    orders = orderService.getAllOrdersByStatus(orderStatus);
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("無效的訂單狀態: " + status));
                }
            } else {
                orders = orderService.getAllOrders();
            }

            log.info("Admin fetched {} orders", orders.size());
            return ResponseEntity.ok(ApiResponse.success("查詢成功", orders));
        } catch (Exception e) {
            log.error("Failed to fetch all orders for admin", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢所有訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 管理員查詢所有訂單（分頁）- 簡潔路由
     */
    @GetMapping("/admin")
    @Operation(summary = "管理員查詢訂單", description = "管理員專用：分頁查詢系統中所有的訂單")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAdminOrders(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Parameter(description = "頁碼，從0開始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁大小") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "訂單狀態過濾") @RequestParam(required = false) String status) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<OrderResponse> orders;
            
            // 如果沒有提供Authorization header，直接返回所有訂單（向後兼容）
            if (authHeader == null || authHeader.isEmpty() || !authHeader.startsWith("Bearer ")) {
                log.info("No valid auth header provided, returning all orders for compatibility");
                
                if (status != null && !status.isEmpty()) {
                    try {
                        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                        orders = orderService.getAllOrdersByStatus(orderStatus, pageable);
                    } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                .body(ApiResponse.error("無效的訂單狀態: " + status));
                    }
                } else {
                    orders = orderService.getAllOrders(pageable);
                }
                
                log.info("Fetched page {} of all orders, total elements: {}", page, orders.getTotalElements());
                return ResponseEntity.ok(ApiResponse.success("查詢成功", orders));
            }

            // 從Token中獲取用戶信息
            String token = authHeader.substring(7); // 移除 "Bearer " 前綴
            String username = jwtTokenUtil.getUsernameFromToken(token);
            String userRole = jwtTokenUtil.getRoleFromToken(token);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            log.info("User {} with role {} requesting orders", username, userRole);

            // 檢查是否為管理員
            if ("ADMIN".equals(userRole)) {
                // 管理員可以查看所有訂單
                if (status != null && !status.isEmpty()) {
                    try {
                        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                        orders = orderService.getAllOrdersByStatus(orderStatus, pageable);
                    } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                .body(ApiResponse.error("無效的訂單狀態: " + status));
                    }
                } else {
                    orders = orderService.getAllOrders(pageable);
                }
                log.info("Admin {} fetched page {} of all orders, total elements: {}", 
                        username, page, orders.getTotalElements());
            } else {
                // 普通用戶只能查看自己的訂單
                if (userId == null) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
                }
                
                if (status != null && !status.isEmpty()) {
                    try {
                        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                        orders = orderService.getOrdersByStatus(userId, orderStatus, pageable);
                    } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest()
                                .body(ApiResponse.error("無效的訂單狀態: " + status));
                    }
                } else {
                    orders = orderService.getOrdersByUserId(userId, pageable);
                }
                log.info("User {} fetched page {} of their orders, total elements: {}", 
                        username, page, orders.getTotalElements());
            }

            return ResponseEntity.ok(ApiResponse.success("查詢成功", orders));
        } catch (Exception e) {
            log.error("Failed to fetch orders for admin", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 管理員查詢所有訂單（分頁）
     */
    @GetMapping("/admin/all/page")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理員查詢所有訂單（分頁）", description = "管理員專用：分頁查詢系統中所有的訂單")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrdersForAdminWithPagination(
            @Parameter(description = "頁碼，從0開始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "訂單狀態過濾") @RequestParam(required = false) String status) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<OrderResponse> orders;
            
            if (status != null && !status.isEmpty()) {
                try {
                    Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                    orders = orderService.getAllOrdersByStatus(orderStatus, pageable);
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("無效的訂單狀態: " + status));
                }
            } else {
                orders = orderService.getAllOrders(pageable);
            }

            log.info("Admin fetched page {} of orders, total elements: {}", page, orders.getTotalElements());
            return ResponseEntity.ok(ApiResponse.success("查詢成功", orders));
        } catch (Exception e) {
            log.error("Failed to fetch all orders for admin with pagination", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢所有訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 管理員更新任意訂單狀態
     */
    @PutMapping("/admin/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理員更新訂單狀態", description = "管理員專用：更新任意訂單的狀態")
    public ResponseEntity<ApiResponse<OrderResponse>> updateAnyOrderStatus(
            @Parameter(description = "訂單ID") @PathVariable Long orderId,
            @Parameter(description = "新的訂單狀態") @RequestParam String status) {
        try {
            Order.OrderStatus orderStatus;
            try {
                orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無效的訂單狀態: " + status));
            }

            OrderResponse updatedOrder = orderService.updateAnyOrderStatus(orderId, orderStatus);
            log.info("Admin updated order {} status to {}", orderId, orderStatus);
            return ResponseEntity.ok(ApiResponse.success("訂單狀態更新成功", updatedOrder));
        } catch (Exception e) {
            log.error("Failed to update order status for order: {}", orderId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("更新訂單狀態失敗: " + e.getMessage()));
        }
    }

    /**
     * 查詢使用者的訂單（分頁）
     */
    @GetMapping("/page")
    @Operation(summary = "查詢訂單列表（分頁）", description = "分頁查詢當前使用者的訂單")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrdersWithPagination(
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "頁碼，從0開始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁大小") @RequestParam(defaultValue = "10") int size) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<OrderResponse> orders = orderService.getOrdersByUserId(userId, pageable);

            return ResponseEntity.ok(ApiResponse.success("查詢成功", orders));
        } catch (Exception e) {
            log.error("Failed to fetch orders with pagination", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 查詢單一訂單詳情 - 簡潔路由
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "查詢訂單詳情", description = "根據訂單ID查詢訂單詳細資訊")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByIdSimple(
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "訂單ID") @PathVariable Long orderId) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            OrderResponse order = orderService.getOrderById(orderId, userId);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", order));
        } catch (Exception e) {
            log.error("Failed to fetch order by ID: {}", orderId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 管理員查詢單一訂單詳情
     */
    @GetMapping("/admin/detail/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理員查詢訂單詳情", description = "管理員專用：查詢任意訂單的詳細資訊")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByIdForAdmin(
            @Parameter(description = "訂單ID") @PathVariable Long orderId) {
        try {
            // 管理員可以查看任意訂單，所以我們需要一個不檢查userId的方法
            OrderResponse order = orderService.getOrderByIdForAdmin(orderId);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", order));
        } catch (Exception e) {
            log.error("Admin failed to fetch order by ID: {}", orderId, e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("查詢訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 查詢單一訂單詳情
     */
    @GetMapping("/detail/{orderId}")
    @Operation(summary = "查詢訂單詳情", description = "根據訂單ID查詢訂單詳細資訊")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "訂單ID") @PathVariable Long orderId) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            OrderResponse order = orderService.getOrderById(orderId, userId);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", order));
        } catch (Exception e) {
            log.error("Failed to fetch order by ID: {}", orderId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢訂單失敗: " + e.getMessage()));
        }
    }

    /**
     * 更新訂單狀態
     */
    @PutMapping("/{orderId}/status")
    @Operation(summary = "更新訂單狀態", description = "更新指定訂單的狀態")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "訂單ID") @PathVariable Long orderId,
            @Parameter(description = "新的訂單狀態") @RequestParam String status) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            Order.OrderStatus orderStatus;
            try {
                orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無效的訂單狀態: " + status));
            }

            OrderResponse updatedOrder = orderService.updateOrderStatus(orderId, userId, orderStatus);
            return ResponseEntity.ok(ApiResponse.success("訂單狀態更新成功", updatedOrder));
        } catch (Exception e) {
            log.error("Failed to update order status for order: {}", orderId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("更新訂單狀態失敗: " + e.getMessage()));
        }
    }

    /**
     * 查詢使用者訂單統計
     */
    @GetMapping("/statistics")
    @Operation(summary = "查詢訂單統計", description = "查詢當前使用者的訂單統計資訊")
    public ResponseEntity<ApiResponse<OrderService.OrderStatistics>> getOrderStatistics(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtTokenUtil.getUserIdFromToken(token);

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("無法從 Token 中獲取使用者ID"));
            }

            OrderService.OrderStatistics statistics = orderService.getOrderStatistics(userId);
            return ResponseEntity.ok(ApiResponse.success("查詢成功", statistics));
        } catch (Exception e) {
            log.error("Failed to fetch order statistics", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("查詢訂單統計失敗: " + e.getMessage()));
        }
    }
}

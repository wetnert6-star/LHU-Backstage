package com.example.lhubackend.dto.response;

import com.example.lhubackend.entity.Order;
import com.example.lhubackend.entity.OrderItem;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "訂單回應")
public class OrderResponse {

    @Schema(description = "訂單編號", example = "1")
    private Long orderId;

    @Schema(description = "使用者ID", example = "1")
    private Long userId;

    @Schema(description = "使用者名稱", example = "D12345")
    private String username;

    @Schema(description = "真實姓名", example = "張小明")
    private String realName;

    @Schema(description = "訂單編號（格式化）", example = "BO20250115001")
    private String orderNumber;

    @Schema(description = "訂單狀態", example = "PROCESSING")
    private String status;

    @Schema(description = "訂單狀態顯示名稱", example = "處理中")
    private String statusDisplayName;

    @Schema(description = "取貨方式", example = "宅配取貨")
    private String pickupMethod;

    @Schema(description = "總金額", example = "970.00")
    private BigDecimal totalAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "訂購日期", example = "2025-01-15 10:30:00")
    private LocalDateTime orderDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "建立時間", example = "2025-01-15 10:30:00")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新時間", example = "2025-01-15 10:30:00")
    private LocalDateTime updatedAt;

    @Schema(description = "訂單項目列表")
    private List<OrderItemResponse> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "訂單項目回應")
    public static class OrderItemResponse {

        @Schema(description = "訂單項目ID", example = "1")
        private Long orderItemId;

        @Schema(description = "書名", example = "計算機概論")
        private String bookTitle;

        @Schema(description = "書號/ISBN", example = "BO20250115001")
        private String isbn;

        @Schema(description = "出版社", example = "某出版社")
        private String publisher;

        @Schema(description = "數量", example = "1")
        private Integer quantity;

        @Schema(description = "單價", example = "450.00")
        private BigDecimal price;

        @Schema(description = "小計", example = "450.00")
        private BigDecimal subtotal;

        public static OrderItemResponse fromEntity(OrderItem item) {
            return OrderItemResponse.builder()
                    .orderItemId(item.getOrderItemId())
                    .bookTitle(item.getBookTitle())
                    .isbn(item.getIsbn())
                    .publisher(item.getPublisher())
                    .quantity(item.getQuantity())
                    .price(item.getPrice())
                    .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .build();
        }
    }

    public static OrderResponse fromEntity(Order order) {
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .userId(order.getUserId())
                .username(order.getUser() != null ? order.getUser().getUsername() : null)
                .realName(order.getUser() != null ? order.getUser().getUsername() : null) // 現在 username 就是姓名
                .orderNumber(formatOrderNumber(order.getOrderId(), order.getOrderDate()))
                .status(order.getStatus().name())
                .statusDisplayName(order.getStatus().getDisplayName())
                .pickupMethod(order.getPickupMethod())
                .totalAmount(order.getTotalAmount())
                .orderDate(order.getOrderDate())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getOrderItems() != null ? 
                       order.getOrderItems().stream()
                           .map(OrderItemResponse::fromEntity)
                           .collect(Collectors.toList()) : 
                       List.of())
                .build();
    }

    private static String formatOrderNumber(Long orderId, LocalDateTime orderDate) {
        return String.format("BO%04d%02d%02d%03d", 
                orderDate.getYear(),
                orderDate.getMonthValue(),
                orderDate.getDayOfMonth(),
                orderId);
    }
}

package com.example.lhubackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "新增訂單請求")
public class CreateOrderRequest {

    @NotBlank(message = "取貨方式不能為空")
    @Size(max = 50, message = "取貨方式長度不能超過50字元")
    @Schema(description = "取貨方式", example = "宅配取貨")
    private String pickupMethod;

    @NotEmpty(message = "訂單項目不能為空")
    @Valid
    @Schema(description = "訂單項目列表")
    private List<OrderItemRequest> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "訂單項目")
    public static class OrderItemRequest {

        @NotBlank(message = "書名不能為空")
        @Size(max = 200, message = "書名長度不能超過200字元")
        @Schema(description = "書名", example = "計算機概論")
        private String bookTitle;

        @Size(max = 20, message = "ISBN長度不能超過20字元")
        @Schema(description = "書號/ISBN", example = "BO20250115001")
        private String isbn;

        @Size(max = 100, message = "出版社長度不能超過100字元")
        @Schema(description = "出版社", example = "某出版社")
        private String publisher;

        @Schema(description = "數量", example = "1")
        private Integer quantity;

        @Schema(description = "單價", example = "450.00")
        private java.math.BigDecimal price;
    }
}

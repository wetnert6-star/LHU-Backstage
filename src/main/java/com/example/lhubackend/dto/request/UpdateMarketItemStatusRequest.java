package com.example.lhubackend.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * 更新商品狀態請求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMarketItemStatusRequest {

    @NotNull(message = "商品ID不能為空")
    private Long itemId;

    @NotBlank(message = "狀態不能為空")
    private String status; // "拍賣中", "交易完成", "交易取消", "商品下架"

    @NotBlank(message = "更新者不能為空")
    private String updateBy;
}

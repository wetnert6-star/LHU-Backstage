package com.example.lhubackend.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * 聯絡記錄請求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemContactRequest {

    @NotNull(message = "商品ID不能為空")
    private Long itemId;

    @NotBlank(message = "使用者帳號不能為空")
    private String userAccount;

    @Size(max = 500, message = "聯絡訊息長度不能超過500字符")
    private String contactMessage;
}

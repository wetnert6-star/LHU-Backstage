package com.example.lhubackend.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 查詢商品請求DTO（後台管理）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryMarketItemRequest {

    private Long itemId;
    private String itemPrincipalName; // 委託人名稱
    private String itemName; // 商品名稱
    private String itemType; // 交易類型
    private String itemStatus; // 交易狀態
    private String itemCategory; // 商品類別
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}

package com.example.lhubackend.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * 商品列表響應DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketItemResponse {

    private String principal; // 委託人暱稱
    private String itemId;
    private String itemName;
    private String itemType; // 交易類型
    private String itemStatus; // 交易狀態
    private String itemCategory; // 商品分類
    private String itemStartDate; // 上架日期
    private String itemEndDate; // 下架日期
    private BigDecimal itemPrice;
    private String itemImage; // 圖片URL或Base64
    private String itemInfo; // 商品描述
    private long daysRemaining; // 剩餘天數
    private int pages; // 總頁數
}

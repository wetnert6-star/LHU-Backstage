package com.example.lhubackend.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * 查詢商品響應DTO（後台管理）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryMarketItemResponse {

    private String itemId;
    private String itemName;
    private String itemType; // 交易類型(買/賣)
    private String itemStatus; // 交易狀態
    private String itemCategory; // 商品類別
    private String itemStartDate;
    private String itemEndDate;
    private BigDecimal itemPrice;
    private String itemImage;
    private String itemInfo;
    private String updateTime;
    private String updator;

    // 委託人資訊
    private String userId;
    private String userName;
    private String userNickname;
    private String userAccount;
}

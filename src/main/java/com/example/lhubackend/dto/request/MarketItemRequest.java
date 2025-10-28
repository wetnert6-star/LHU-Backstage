package com.example.lhubackend.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品請求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketItemRequest {

    private Long itemId;

    @NotBlank(message = "使用者帳號不能為空")
    private String userAccount;

    private Long itemPrincipal;

    @NotBlank(message = "商品名稱不能為空")
    @Size(max = 100, message = "商品名稱長度不能超過100字符")
    private String itemName;

    @NotBlank(message = "交易類型不能為空")
    private String itemType; // "買東西" 或 "賣東西"

    private String itemStatus; // "拍賣中", "交易完成", "交易取消", "商品下架"

    @NotBlank(message = "商品分類不能為空")
    private String itemCategory; // "餐券票券", "數位資訊", "精品服飾", "生活家電", "圖書玩具", "其他"

    private LocalDateTime itemStartDate;

    private LocalDateTime itemEndDate;

    @NotNull(message = "商品價格不能為空")
    @DecimalMin(value = "0.01", message = "商品價格必須大於0")
    private BigDecimal itemPrice;

    private String itemImage;

    @Size(max = 500, message = "商品描述長度不能超過500字符")
    private String itemInfo;

    // 搜尋相關欄位
    private String keyword;

    /**
     * 商品排序方式(刊登時間：createTime, 剩餘天數：daysRemaining)
     */
    private String sortCondition;

    /**
     * 分頁參數
     */
    private Integer page = 0;
    private Integer size = 10;

    // Base64圖片資料
    private String base64Image;
}

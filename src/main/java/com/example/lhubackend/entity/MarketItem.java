package com.example.lhubackend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 二手市集商品表
 */
@Entity
@Table(name = "market_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long itemId;

    @Column(name = "item_principal", nullable = false)
    private Long itemPrincipal;

    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Column(name = "item_type", nullable = false)
    private Byte itemType; // 0:買東西、1:賣東西

    @Column(name = "item_status", nullable = false)
    private Byte itemStatus; // 0:拍賣中、1:交易完成、2:交易取消、3:商品下架

    @Column(name = "item_category", nullable = false)
    private Byte itemCategory; // 0:餐券票券、1:數位資訊、2:精品服飾、3:生活家電、4:圖書玩具、5:其他

    @Column(name = "item_start_date", nullable = false)
    private LocalDateTime itemStartDate;

    @Column(name = "item_end_date", nullable = false)
    private LocalDateTime itemEndDate;

    @Column(name = "item_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal itemPrice;

    @Column(name = "item_image", length = 255)
    private String itemImage;

    @Column(name = "item_info", length = 500)
    private String itemInfo;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(name = "updator", length = 50)
    private String updator;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createTime = now;
        this.updateTime = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}

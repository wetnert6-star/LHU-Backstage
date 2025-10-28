package com.example.lhubackend.enums;

/**
 * 商品狀態枚舉
 */
public enum ItemStatus {
    ON_AUCTION((byte) 0, "拍賣中"),
    TRANSACTION_COMPLETED((byte) 1, "交易完成"),
    TRANSACTION_CANCELLED((byte) 2, "交易取消"),
    ITEM_REMOVED((byte) 3, "商品下架");

    private final byte value;
    private final String description;

    ItemStatus(byte value, String description) {
        this.value = value;
        this.description = description;
    }

    public byte getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static ItemStatus fromValue(byte value) {
        for (ItemStatus status : ItemStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("無效的商品狀態代號: " + value);
    }

    public static String getDescriptionFromValue(byte value) {
        for (ItemStatus status : ItemStatus.values()) {
            if (status.getValue() == value) {
                return status.getDescription();
            }
        }
        throw new IllegalArgumentException("無效的商品狀態代號: " + value);
    }

    public static byte getValueFromDescription(String description) {
        for (ItemStatus status : ItemStatus.values()) {
            if (status.getDescription().equals(description)) {
                return status.getValue();
            }
        }
        throw new IllegalArgumentException("無效的商品狀態描述: " + description);
    }
}

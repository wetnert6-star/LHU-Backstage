package com.example.lhubackend.enums;

/**
 * 商品類別枚舉
 */
public enum ItemCategory {
    VOUCHERS_AND_TICKETS((byte)0, "餐券票券"),
    DIGITAL_INFORMATION((byte)1, "數位資訊"),
    FASHION_AND_ACCESSORIES((byte)2, "精品服飾"),
    HOME_APPLIANCES((byte)3, "生活家電"),
    BOOKS_AND_TOYS((byte)4, "圖書玩具"),
    OTHERS((byte)5, "其他");

    private final byte value;
    private final String description;

    ItemCategory(byte value, String description) {
        this.value = value;
        this.description = description;
    }

    public byte getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static byte getValueFromDescription(String description) {
        for (ItemCategory category : ItemCategory.values()) {
            if (category.getDescription().equals(description)) {
                return category.getValue();
            }
        }
        throw new IllegalArgumentException("無效的商品類別描述: " + description);
    }

    public static String getDescriptionFromValue(byte value) {
        for (ItemCategory category : ItemCategory.values()) {
            if (category.getValue() == value) {
                return category.getDescription();
            }
        }
        throw new IllegalArgumentException("無效的商品類別值: " + value);
    }

    public static ItemCategory fromValue(byte value) {
        for (ItemCategory category : ItemCategory.values()) {
            if (category.getValue() == value) {
                return category;
            }
        }
        throw new IllegalArgumentException("無效的商品類別值: " + value);
    }
}

package com.example.lhubackend.enums;

/**
 * 交易類型枚舉
 */
public enum ItemType {
    BUY((byte)0, "買東西"),
    SELL((byte)1, "賣東西");

    private final byte value;
    private final String description;

    ItemType(byte value, String description) {
        this.value = value;
        this.description = description;
    }

    public byte getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static String getDescriptionFromValue(byte value) {
        for (ItemType type : ItemType.values()) {
            if (type.getValue() == value) {
                return type.getDescription();
            }
        }
        throw new IllegalArgumentException("無效的交易類型代號: " + value);
    }

    public static byte getValueFromDescription(String description) {
        for (ItemType type : ItemType.values()) {
            if (type.getDescription().equals(description)) {
                return type.getValue();
            }
        }
        throw new IllegalArgumentException("無效的交易類型描述: " + description);
    }

    public static ItemType fromValue(byte value) {
        for (ItemType type : ItemType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("無效的交易類型代號: " + value);
    }
}

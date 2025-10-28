package com.example.lhubackend.enums;

/**
 * 聯絡記錄狀態枚舉
 */
public enum ContactStatus {
    NOT_NOTIFIED((byte) 0, "未通知"),
    NOTIFIED((byte) 1, "已通知");

    private final byte value;
    private final String description;

    ContactStatus(byte value, String description) {
        this.value = value;
        this.description = description;
    }

    public byte getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static ContactStatus fromValue(byte value) {
        for (ContactStatus status : ContactStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("無效的聯絡狀態代號: " + value);
    }

    public static String getDescriptionFromValue(byte value) {
        for (ContactStatus status : ContactStatus.values()) {
            if (status.getValue() == value) {
                return status.getDescription();
            }
        }
        throw new IllegalArgumentException("無效的聯絡狀態代號: " + value);
    }

    public static byte getValueFromDescription(String description) {
        for (ContactStatus status : ContactStatus.values()) {
            if (status.getDescription().equals(description)) {
                return status.getValue();
            }
        }
        throw new IllegalArgumentException("無效的聯絡狀態描述: " + description);
    }
}

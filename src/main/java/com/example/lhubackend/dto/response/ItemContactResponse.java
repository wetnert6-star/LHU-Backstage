package com.example.lhubackend.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 聯絡記錄響應DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemContactResponse {

    private String recordId;
    private String itemId;
    private String itemName;
    private String userId;
    private String userName;
    private String userNickname;
    private String userAccount;
    private String contactStatus;
    private String contactMessage;
    private String createTime;
}

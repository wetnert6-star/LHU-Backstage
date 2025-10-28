package com.example.lhubackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 頭像回應 DTO
 * 基於參考檔案建立
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvatarResponse {
    
    /**
     * 頭像資料 (Base64 data URL 格式)
     * 格式: data:image/...;base64,xxx
     */
    private String avatar;
}

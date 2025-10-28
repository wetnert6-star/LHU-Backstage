package com.example.lhubackend.dto.response;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaptchaResponse {
    
    /**
     * 驗證碼UUID（用於驗證時識別）
     */
    private String uuid;
    
    /**
     * 驗證碼圖片（Base64編碼）
     */
    private String image;
    
    /**
     * 驗證碼有效期（分鐘）
     */
    private int expiryMinutes;
}

package com.example.lhubackend.service;

import com.example.lhubackend.dto.response.CaptchaResponse;

/**
 * 驗證碼服務接口
 */
public interface CaptchaService {
    
    /**
     * 生成驗證碼
     * @return 驗證碼響應對象（包含圖片和UUID）
     */
    CaptchaResponse generateCaptcha();
    
    /**
     * 驗證驗證碼
     * @param uuid 驗證碼唯一標識
     * @param code 用戶輸入的驗證碼
     * @return 驗證結果
     */
    boolean verifyCaptcha(String uuid, String code);
    
    /**
     * 清理過期的驗證碼
     * @return 清理的數量
     */
    int cleanupExpiredCaptcha();
}

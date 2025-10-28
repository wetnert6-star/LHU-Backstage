package com.example.lhubackend.config;

import com.example.lhubackend.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CaptchaCleanupTask {
    
    private final CaptchaService captchaService;
    
    /**
     * 每5分鐘清理一次過期的驗證碼
     */
    @Scheduled(fixedRate = 300000) // 5分鐘 = 300000毫秒
    public void cleanupExpiredCaptcha() {
        try {
            int cleanupCount = captchaService.cleanupExpiredCaptcha();
            if (cleanupCount > 0) {
                log.info("Cleanup expired captcha codes: {}", cleanupCount);
            }
        } catch (Exception e) {
            log.error("Failed to cleanup expired captcha codes", e);
        }
    }
}

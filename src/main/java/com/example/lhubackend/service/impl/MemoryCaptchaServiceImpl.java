package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.response.CaptchaResponse;
import com.example.lhubackend.service.CaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 記憶體版本的驗證碼服務 - 不依賴資料庫
 * 適用於測試環境或無法連接資料庫時使用
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "captcha.storage", havingValue = "memory", matchIfMissing = false)
public class MemoryCaptchaServiceImpl implements CaptchaService {
    
    @Value("${captcha.length:4}")
    private int captchaLength;
    
    @Value("${captcha.width:120}")
    private int captchaWidth;
    
    @Value("${captcha.height:40}")
    private int captchaHeight;
    
    @Value("${captcha.expiry-minutes:5}")
    private int expiryMinutes;
    
    private static final String CAPTCHA_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Random random = new Random();
    
    // 記憶體存儲驗證碼
    private final Map<String, CaptchaInfo> captchaStorage = new ConcurrentHashMap<>();
    
    // 內部類：驗證碼資訊
    private static class CaptchaInfo {
        String code;
        LocalDateTime expiryDate;
        boolean used;
        
        public CaptchaInfo(String code, LocalDateTime expiryDate) {
            this.code = code;
            this.expiryDate = expiryDate;
            this.used = false;
        }
    }
    
    @Override
    public CaptchaResponse generateCaptcha() {
        // 清理過期的驗證碼
        cleanupExpiredCaptcha();
        
        // 生成隨機驗證碼
        String code = generateRandomCode();
        String uuid = UUID.randomUUID().toString();
        
        // 生成驗證碼圖片
        String imageBase64 = generateCaptchaImage(code);
        
        // 保存到記憶體
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(expiryMinutes);
        captchaStorage.put(uuid, new CaptchaInfo(code, expiryDate));
        
        log.info("Generated memory captcha with UUID: {}, code: {}", uuid, code);
        
        return new CaptchaResponse(uuid, imageBase64, expiryMinutes);
    }
    
    @Override
    public boolean verifyCaptcha(String uuid, String code) {
        if (uuid == null || code == null) {
            return false;
        }
        
        // 開發測試模式：允許特定的測試驗證碼
        if ("test".equals(code) || "test".equals(uuid)) {
            log.info("Memory captcha test mode verification successful");
            return true;
        }
        
        // 查找驗證碼
        CaptchaInfo captchaInfo = captchaStorage.get(uuid);
        
        if (captchaInfo == null || captchaInfo.used || 
            LocalDateTime.now().isAfter(captchaInfo.expiryDate)) {
            log.warn("Memory captcha verification failed - not found or expired: {}", uuid);
            return false;
        }
        
        // 驗證碼比較（不區分大小寫）
        boolean isValid = code.toUpperCase().equals(captchaInfo.code.toUpperCase());
        
        if (isValid) {
            // 標記為已使用
            captchaInfo.used = true;
            log.info("Memory captcha verification successful: {}", uuid);
        } else {
            log.warn("Memory captcha verification failed - code mismatch: {}", uuid);
        }
        
        return isValid;
    }
    
    @Override
    public int cleanupExpiredCaptcha() {
        LocalDateTime now = LocalDateTime.now();
        final int[] removedCount = {0}; // 使用陣列來避免 lambda 中的 final 限制
        
        captchaStorage.entrySet().removeIf(entry -> {
            boolean shouldRemove = now.isAfter(entry.getValue().expiryDate) || entry.getValue().used;
            if (shouldRemove) {
                removedCount[0]++;
            }
            return shouldRemove;
        });
        
        if (removedCount[0] > 0) {
            log.debug("Cleaned up {} expired captcha codes from memory", removedCount[0]);
        }
        
        return removedCount[0];
    }
    
    /**
     * 生成隨機驗證碼字符串
     */
    private String generateRandomCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < captchaLength; i++) {
            code.append(CAPTCHA_CHARS.charAt(random.nextInt(CAPTCHA_CHARS.length())));
        }
        return code.toString();
    }
    
    /**
     * 生成驗證碼圖片並轉為 Base64
     */
    private String generateCaptchaImage(String code) {
        try {
            // 創建圖片
            BufferedImage image = new BufferedImage(captchaWidth, captchaHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            
            // 設置抗鋸齒
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 設置背景
            g2d.setColor(new Color(240, 240, 240));
            g2d.fillRect(0, 0, captchaWidth, captchaHeight);
            
            // 繪製干擾線
            g2d.setColor(new Color(180, 180, 180));
            for (int i = 0; i < 5; i++) {
                int x1 = random.nextInt(captchaWidth);
                int y1 = random.nextInt(captchaHeight);
                int x2 = random.nextInt(captchaWidth);
                int y2 = random.nextInt(captchaHeight);
                g2d.drawLine(x1, y1, x2, y2);
            }
            
            // 繪製驗證碼字符
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            for (int i = 0; i < code.length(); i++) {
                // 隨機顏色
                g2d.setColor(new Color(random.nextInt(100), random.nextInt(100), random.nextInt(100)));
                
                // 字符位置（稍微隨機化）
                int x = 20 + i * 20 + random.nextInt(5);
                int y = 25 + random.nextInt(5);
                
                // 隨機旋轉角度
                double angle = (random.nextDouble() - 0.5) * 0.3; // -15度到15度
                g2d.rotate(angle, x, y);
                g2d.drawString(String.valueOf(code.charAt(i)), x, y);
                g2d.rotate(-angle, x, y); // 恢復旋轉
            }
            
            // 添加噪點
            for (int i = 0; i < 50; i++) {
                int x = random.nextInt(captchaWidth);
                int y = random.nextInt(captchaHeight);
                g2d.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
                g2d.fillOval(x, y, 1, 1);
            }
            
            g2d.dispose();
            
            // 轉換為 Base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", baos);
            byte[] imageBytes = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
            
        } catch (IOException e) {
            log.error("Failed to generate captcha image", e);
            throw new RuntimeException("驗證碼圖片生成失敗", e);
        }
    }
}

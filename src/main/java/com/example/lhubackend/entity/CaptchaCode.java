package com.example.lhubackend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "captcha_codes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaCode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String uuid;
    
    @Column(nullable = false, length = 10)
    private String code;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime expiryDate;
    
    @Column(nullable = false)
    private boolean used = false;
    
    // 檢查驗證碼是否過期
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }
    
    // 檢查驗證碼是否可用
    public boolean isValid() {
        return !used && !isExpired();
    }
    
    public CaptchaCode(String uuid, String code, LocalDateTime expiryDate) {
        this.uuid = uuid;
        this.code = code;
        this.createdAt = LocalDateTime.now();
        this.expiryDate = expiryDate;
        this.used = false;
    }
}

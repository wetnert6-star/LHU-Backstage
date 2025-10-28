package com.example.lhubackend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Unicode測試數據初始化器
 * 用於在應用程序啟動後插入正確的UTF-8編碼測試數據
 */
@Component
public class UnicodeDataInitializer implements CommandLineRunner {
    
    private final JdbcTemplate jdbcTemplate;
    
    public UnicodeDataInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        
        // 檢查repairs表是否為空，如果為空則插入測試數據
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM repairs", Integer.class);
        
        if (count == null || count == 0) {
            System.out.println("=== 插入UTF-8測試數據 ===");
            
            // 使用parameterized query避免SQL injection並確保UTF-8編碼
            jdbcTemplate.update(
                "INSERT INTO repairs (category, location, description, contact_info, timestamp, status, created_at) VALUES (?, ?, ?, ?, GETDATE(), ?, GETDATE())",
                "投影設備", "A201教室", "投影機畫面模糊，需要調整焦距", "admin@example.com", "PENDING"
            );
            
            jdbcTemplate.update(
                "INSERT INTO repairs (category, location, description, contact_info, timestamp, status, created_at) VALUES (?, ?, ?, ?, GETDATE(), ?, GETDATE())",
                "網路設備", "B305電腦教室", "網路連線不穩定，經常斷線", "tech@example.com", "IN_PROGRESS"
            );
            
            jdbcTemplate.update(
                "INSERT INTO repairs (category, location, description, contact_info, timestamp, status, created_at) VALUES (?, ?, ?, ?, GETDATE(), ?, GETDATE())",
                "空調設備", "C101會議室", "空調溫度調節不良，溫度過低", "facility@example.com", "COMPLETED"
            );
            
            System.out.println("=== UTF-8測試數據插入完成 ===");
        }
        
        // 同樣處理users表
        Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE student_id IN ('STUDENT001', 'STUDENT002')", Integer.class);
        
        if (userCount == null || userCount == 0) {
            System.out.println("=== 更新users表UTF-8數據 ===");
            
            // 檢查並更新現有用戶的中文信息（現在 username 存放姓名）
            jdbcTemplate.update(
                "UPDATE users SET username = ?, department = ?, grade = ? WHERE student_id = ?",
                "李小明", "資訊工程學系", "大二", "ADMIN001"
            );
            
            System.out.println("=== users表UTF-8數據更新完成 ===");
        }
    }
}

package com.example.lhubackend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username; // 姓名

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // 註冊表單新增欄位
    @Column(name = "student_id", unique = true, nullable = false)
    private String studentId; // 學號

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(length = 255)
    private String department;

    @Column(name = "grade", length = 255)
    private String grade;

    @Column(name = "avatar", length = 255)
    private String avatar;

    @Column(name = "qrcode_url", length = 500)
    private String qrcodeUrl; // QR Code 圖片 URL

    @Column(name = "qrcode_signature", length = 500)
    private String qrcodeSignature; // QR Code 驗證簽章

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Role role = Role.STUDENT;

    // TODO: 暫時註解掉，等資料庫添加 enabled 欄位後再啟用
    // @Column(nullable = false)
    // @Builder.Default
    // private Boolean enabled = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 權限角色枚舉 - 基於 RBAC 模型
     * R1: SYSTEM_ADMIN - 系統管理員 (最高權限)
     * R2: CAMPUS_ADMIN - 校級管理員 (全校資料瀏覽與審核)
     * R3: DEPARTMENT_ADMIN - 單位管理員 (單位層級資料操作)
     * R4: TEACHER_STAFF - 教師/職員 (教學與行政相關操作)
     * R5: STUDENT - 學生 (一般使用者)
     */
    public enum Role {
        SYSTEM_ADMIN,       // R1: 系統管理員
        CAMPUS_ADMIN,       // R2: 校級管理員
        DEPARTMENT_ADMIN,   // R3: 單位管理員
        TEACHER_STAFF,      // R4: 教師/職員
        STUDENT,            // R5: 學生
        
        // 向下兼容舊角色 (標記為已棄用)
        @Deprecated
        ADMIN,              // 舊版管理員，對應 SYSTEM_ADMIN
        @Deprecated
        USER                // 舊版用戶，對應 STUDENT
    }

    public enum Gender {
        男, 女, 其他
    }
}

-- ============================================
-- 校園APP RBAC測試帳號初始化腳本
-- 建立日期: 2025-10-27
-- 說明: 建立 R1-R5 完整角色測試帳號
-- ============================================

USE lhu_backend;
GO

-- 1. 清除現有測試資料 (保留真實用戶)
PRINT '正在清除舊的測試資料...';
DELETE FROM users WHERE student_id IN ('admin', 'user', 'student', 'ADMIN001', 'CAMPUS001', 'DEPT001', 'TEACHER001', 'STUDENT001');
GO

-- 2. 建立 R1-R5 測試帳號
PRINT '========================================';
PRINT '開始建立 RBAC 測試帳號...';
PRINT '========================================';

-- R1: 系統管理員 (SYSTEM_ADMIN)
PRINT '';
PRINT '🏛️ [R1] 建立系統管理員帳號...';
INSERT INTO users (username, student_id, password, email, phone, gender, department, role, created_at, updated_at)
VALUES (
    N'系統管理員',
    N'admin',
    N'$2a$10$pG4y7DmwUvEEkr88mAmeruch2esK88r4E8OCAIbIrWU6Y5Pz3/hQm',  -- admin123
    N'admin@lhu.edu.tw',
    N'0912-345-001',
    N'男',
    N'資訊管理處',
    N'SYSTEM_ADMIN',
    GETDATE(),
    GETDATE()
);
PRINT '✓ 帳號: admin / 密碼: admin123';

-- R2: 校級管理員 (CAMPUS_ADMIN)
PRINT '';
PRINT '🧑‍💼 [R2] 建立校級管理員帳號...';
INSERT INTO users (username, student_id, password, email, phone, gender, department, role, created_at, updated_at)
VALUES (
    N'校級管理員',
    N'campus',
    N'$2a$10$.zmpKSzJnWGoH8bSIVgMIOgdRJiO9AvQCZweDBRPN0OWC4QmVbTga',  -- campus123
    N'campus@lhu.edu.tw',
    N'0912-345-002',
    N'女',
    N'教務處',
    N'CAMPUS_ADMIN',
    GETDATE(),
    GETDATE()
);
PRINT '✓ 帳號: campus / 密碼: campus123';

-- R3: 單位管理員 (DEPARTMENT_ADMIN)
PRINT '';
PRINT '🏢 [R3] 建立單位管理員帳號...';
INSERT INTO users (username, student_id, password, email, phone, gender, department, role, created_at, updated_at)
VALUES (
    N'資工系管理員',
    N'dept',
    N'$2a$10$tsoDc68apESYoBGsafb6puevwZKgnLqAywUWltQdrEN4rzBrLRIrO',  -- dept123
    N'dept@lhu.edu.tw',
    N'0912-345-003',
    N'男',
    N'資訊工程系',
    N'DEPARTMENT_ADMIN',
    GETDATE(),
    GETDATE()
);
PRINT '✓ 帳號: dept / 密碼: dept123';

-- R4: 教師職員 (TEACHER_STAFF)
PRINT '';
PRINT '👨‍🏫 [R4] 建立教師職員帳號...';
INSERT INTO users (username, student_id, password, email, phone, gender, department, role, created_at, updated_at)
VALUES (
    N'張教授',
    N'teacher',
    N'$2a$10$12Hlf6DHQagXY3VkHoUJRuBsT6.2lK2aWJS3cBYs3onCJVRVEovYC',  -- teacher123
    N'teacher@lhu.edu.tw',
    N'0912-345-004',
    N'男',
    N'資訊工程系',
    N'TEACHER_STAFF',
    GETDATE(),
    GETDATE()
);
PRINT '✓ 帳號: teacher / 密碼: teacher123';

-- R5: 學生 (STUDENT)
PRINT '';
PRINT '🎒 [R5] 建立學生帳號...';
INSERT INTO users (username, student_id, password, email, phone, gender, department, role, created_at, updated_at)
VALUES (
    N'王小明',
    N'student',
    N'$2a$10$xrOyPsExAwQi4.5uVmlgI.YooKkw1LWkgnqlPdird4RUtIxiY.ibG',  -- student123
    N'student@lhu.edu.tw',
    N'0912-345-005',
    N'男',
    N'資訊工程系',
    N'STUDENT',
    GETDATE(),
    GETDATE()
);
PRINT '✓ 帳號: student / 密碼: student123';

-- 額外測試帳號: 123 (系統管理員)
PRINT '';
PRINT '🔧 建立額外測試帳號...';
INSERT INTO users (username, student_id, password, email, phone, gender, department, role, created_at, updated_at)
VALUES (
    N'測試管理員',
    N'123',
    N'$2a$10$nJK.RKi6/n1Ul6yIqNAnj.vV8pEZDe4v9LXVyhB9I9jJEdcehV7SO',  -- 123
    N'123@test.com',
    N'0912-345-123',
    N'男',
    N'測試部門',
    N'SYSTEM_ADMIN',
    GETDATE(),
    GETDATE()
);
PRINT '✓ 帳號: 123 / 密碼: 123';

PRINT '';
PRINT '========================================';
PRINT '✅ RBAC測試帳號建立完成!';
PRINT '========================================';
PRINT '';
PRINT '📋 測試帳號清單:';
PRINT '  🏛️  R1 系統管理員: admin / admin123';
PRINT '  🧑‍💼 R2 校級管理員: campus / campus123';
PRINT '  🏢 R3 單位管理員: dept / dept123';
PRINT '  👨‍🏫 R4 教師職員: teacher / teacher123';
PRINT '  🎒 R5 學生: student / student123';
PRINT '  🔧 測試帳號: 123 / 123';
PRINT '';
PRINT '🌐 登入網址: http://localhost:8087/lhu/admin-dashboard.html';
PRINT '';

-- 3. 驗證建立結果
PRINT '正在驗證建立結果...';
SELECT 
    username AS '使用者名稱',
    student_id AS '帳號',
    email AS 'Email',
    role AS '角色',
    department AS '部門',
    CASE role
        WHEN 'SYSTEM_ADMIN' THEN '🏛️ R1-系統管理員'
        WHEN 'CAMPUS_ADMIN' THEN '🧑‍💼 R2-校級管理員'
        WHEN 'DEPARTMENT_ADMIN' THEN '🏢 R3-單位管理員'
        WHEN 'TEACHER_STAFF' THEN '👨‍🏫 R4-教師職員'
        WHEN 'STUDENT' THEN '🎒 R5-學生'
        ELSE '其他'
    END AS '角色說明'
FROM users
WHERE student_id IN ('admin', 'campus', 'dept', 'teacher', 'student', '123')
ORDER BY 
    CASE role
        WHEN 'SYSTEM_ADMIN' THEN 1
        WHEN 'CAMPUS_ADMIN' THEN 2
        WHEN 'DEPARTMENT_ADMIN' THEN 3
        WHEN 'TEACHER_STAFF' THEN 4
        WHEN 'STUDENT' THEN 5
        ELSE 6
    END;
GO

PRINT '';
PRINT '========================================';
PRINT '🎉 腳本執行完成!';
PRINT '========================================';

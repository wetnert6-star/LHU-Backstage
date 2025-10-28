-- ========================================
-- 修復用戶 student_id
-- 執行此腳本來為 admin 和 user 添加 student_id
-- ========================================

USE lhu2;
GO

PRINT N'正在修復用戶 student_id...';

-- 為 admin 設置正確的 student_id（密碼已經正確）
-- admin / admin123
UPDATE users 
SET student_id = N'admin'
WHERE username = N'admin' AND student_id IS NULL;

PRINT N'✓ admin 的 student_id 已設置為 "admin"';

-- 為 user 設置正確的 student_id（密碼已經正確）
-- user / user123
UPDATE users 
SET student_id = N'user'
WHERE username = N'user' AND student_id IS NULL;

PRINT N'✓ user 的 student_id 已設置為 "user"';

-- student 帳號已經有 student_id，但為了測試方便，也可以改成簡單的 student_id
-- 取消註解下面這行如果想要把 A1234567 改成 student
-- UPDATE users SET student_id = N'student' WHERE username = N'student';

PRINT N'';
PRINT N'✓ 用戶資料已修復';
PRINT N'';
PRINT N'修復後的測試帳號：';
PRINT N'  - admin / admin123 (student_id: admin)';
PRINT N'  - user / user123 (student_id: user)';
PRINT N'  - student / student123 (student_id: student 或 A1234567)';
PRINT N'';

-- 顯示修復後的用戶資料
SELECT 
    id,
    username,
    SUBSTRING(password, 1, 20) + '...' AS password_hash,
    email,
    student_id,
    role,
    department
FROM users
ORDER BY id;

GO

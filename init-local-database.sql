# ========================================
# SQL Server 資料庫初始化腳本
# 建立 lhu2 資料庫及設定
# ========================================

-- 建立資料庫（如果不存在）
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'lhu2')
BEGIN
    CREATE DATABASE lhu2;
    PRINT '✓ 資料庫 lhu2 已建立';
END
ELSE
BEGIN
    PRINT '✓ 資料庫 lhu2 已存在';
END
GO

-- 切換到 lhu2 資料庫
USE lhu2;
GO

-- 設定資料庫定序支援中文（繁體中文）
-- 注意：此操作需要資料庫沒有活動連線
-- 如果資料庫已有資料，請謹慎執行
-- ALTER DATABASE lhu2 COLLATE Chinese_Taiwan_Stroke_CI_AS;
-- GO

-- 確認 sa 使用者有完整權限
IF NOT EXISTS (SELECT * FROM sys.database_principals WHERE name = 'sa' AND type = 'S')
BEGIN
    CREATE USER sa FOR LOGIN sa;
END
GO

EXEC sp_addrolemember 'db_owner', 'sa';
GO

PRINT '✓ 資料庫初始化完成';
PRINT '✓ 使用者 sa 已授予 db_owner 權限';
GO

-- 顯示資料庫資訊
SELECT 
    name AS '資料庫名稱',
    collation_name AS '定序',
    compatibility_level AS '相容性層級',
    state_desc AS '狀態'
FROM sys.databases 
WHERE name = 'lhu2';
GO

PRINT '';
PRINT '========================================';
PRINT '  資料庫連線資訊';
PRINT '========================================';
PRINT '  伺服器: DESKTOP-M21CRKA';
PRINT '  埠號: 1433';
PRINT '  資料庫: lhu2';
PRINT '  帳號: sa';
PRINT '  認證: SQL Server 驗證';
PRINT '========================================';
GO

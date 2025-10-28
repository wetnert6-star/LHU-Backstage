-- 2025-10-16: 新增學生 QR Code 功能欄位
-- 為 users 資料表新增 qrcode_url 和 qrcode_signature 欄位

USE lhu2;
GO

-- 檢查並新增 qrcode_url 欄位
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[users]') AND name = 'qrcode_url')
BEGIN
    ALTER TABLE [dbo].[users]
    ADD qrcode_url NVARCHAR(500) NULL;
    PRINT 'Added qrcode_url column to users table';
END
ELSE
BEGIN
    PRINT 'qrcode_url column already exists';
END
GO

-- 檢查並新增 qrcode_signature 欄位
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[users]') AND name = 'qrcode_signature')
BEGIN
    ALTER TABLE [dbo].[users]
    ADD qrcode_signature NVARCHAR(500) NULL;
    PRINT 'Added qrcode_signature column to users table';
END
ELSE
BEGIN
    PRINT 'qrcode_signature column already exists';
END
GO

PRINT 'QR Code columns migration completed successfully!';
GO

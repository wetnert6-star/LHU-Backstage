-- 等待 SQL Server 完全啟動
WAITFOR DELAY '00:00:05';

-- 創建 lhu2 資料庫（如果不存在）
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'lhu2')
BEGIN
    CREATE DATABASE lhu2;
    PRINT 'Database lhu2 created successfully.';
END
ELSE
BEGIN
    PRINT 'Database lhu2 already exists.';
END
GO

-- 使用 lhu2 資料庫
USE lhu2;
GO

-- 創建用戶表 (如果不存在)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='users' AND xtype='U')
BEGIN
    CREATE TABLE users (
        user_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        username NVARCHAR(50) UNIQUE NOT NULL,
        email NVARCHAR(100) UNIQUE NOT NULL,
        password_hash NVARCHAR(255) NOT NULL,
        full_name NVARCHAR(100),
        phone NVARCHAR(20),
        student_id NVARCHAR(20),
        grade NVARCHAR(10),
        gender NVARCHAR(10),
        role NVARCHAR(20) DEFAULT 'USER',
        is_active BIT DEFAULT 1,
        created_at DATETIME2 DEFAULT GETDATE(),
        updated_at DATETIME2 DEFAULT GETDATE()
    );
    PRINT 'Users table created successfully.';
END
GO

-- 創建投票表 (如果不存在)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='polls' AND xtype='U')
BEGIN
    CREATE TABLE polls (
        poll_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(200) NOT NULL,
        description NVARCHAR(MAX),
        poll_type NVARCHAR(20) DEFAULT 'SINGLE_CHOICE',
        is_active BIT DEFAULT 1,
        created_by BIGINT FOREIGN KEY REFERENCES users(user_id),
        created_at DATETIME2 DEFAULT GETDATE(),
        expires_at DATETIME2
    );
    PRINT 'Polls table created successfully.';
END
GO

-- 創建投票選項表 (如果不存在)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='poll_options' AND xtype='U')
BEGIN
    CREATE TABLE poll_options (
        option_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        poll_id BIGINT FOREIGN KEY REFERENCES polls(poll_id),
        option_text NVARCHAR(500) NOT NULL,
        vote_count INT DEFAULT 0,
        created_at DATETIME2 DEFAULT GETDATE()
    );
    PRINT 'Poll options table created successfully.';
END
GO

-- 創建用戶投票記錄表 (如果不存在)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='user_votes' AND xtype='U')
BEGIN
    CREATE TABLE user_votes (
        vote_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        user_id BIGINT FOREIGN KEY REFERENCES users(user_id),
        poll_id BIGINT FOREIGN KEY REFERENCES polls(poll_id),
        option_id BIGINT FOREIGN KEY REFERENCES poll_options(option_id),
        voted_at DATETIME2 DEFAULT GETDATE(),
        UNIQUE(user_id, poll_id)
    );
    PRINT 'User votes table created successfully.';
END
GO

-- 插入測試管理員用戶（如果不存在）
IF NOT EXISTS (SELECT * FROM users WHERE username = 'admin')
BEGIN
    INSERT INTO users (username, email, password_hash, full_name, role) 
    VALUES ('admin', 'admin@lhu.edu.tw', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '系統管理員', 'ADMIN');
    PRINT 'Admin user created successfully. Password: password';
END
GO

-- 插入測試用戶（如果不存在）
IF NOT EXISTS (SELECT * FROM users WHERE username = 'testuser')
BEGIN
    INSERT INTO users (username, email, password_hash, full_name, student_id, grade, gender, role) 
    VALUES ('testuser', 'test@lhu.edu.tw', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '測試用戶', 'D12345', '大一', '男', 'USER');
    PRINT 'Test user created successfully. Username: testuser, Password: password';
END
GO

-- 插入測試投票（如果不存在）
IF NOT EXISTS (SELECT * FROM polls WHERE title = '學校滿意度調查')
BEGIN
    DECLARE @CreatedBy BIGINT;
    SELECT @CreatedBy = user_id FROM users WHERE username = 'admin';
    
    INSERT INTO polls (title, description, poll_type, created_by, expires_at) 
    VALUES ('學校滿意度調查', '請選擇您對學校整體服務的滿意程度', 'SINGLE_CHOICE', @CreatedBy, DATEADD(DAY, 30, GETDATE()));
    
    DECLARE @PollId BIGINT = SCOPE_IDENTITY();
    
    -- 插入投票選項
    INSERT INTO poll_options (poll_id, option_text) VALUES (@PollId, '非常滿意');
    INSERT INTO poll_options (poll_id, option_text) VALUES (@PollId, '滿意');
    INSERT INTO poll_options (poll_id, option_text) VALUES (@PollId, '普通');
    INSERT INTO poll_options (poll_id, option_text) VALUES (@PollId, '不滿意');
    INSERT INTO poll_options (poll_id, option_text) VALUES (@PollId, '非常不滿意');
    
    PRINT 'Sample poll created successfully.';
END
GO

PRINT 'Database initialization completed successfully!';
PRINT 'You can now login with:';
PRINT '  Admin - Username: admin, Password: password';
PRINT '  Test User - Username: testuser, Password: password';
GO

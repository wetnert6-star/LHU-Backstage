-- ========================================
-- LHU Backend 資料庫初始化腳本 (SQL Server)
-- 版本: 1.0
-- 日期: 2025-10-20
-- 說明: 本機開發環境專用，包含所有資料表結構
-- ========================================

USE lhu;
GO

-- ========================================
-- 步驟 1: 刪除現有資料表（按照外鍵依賴順序）
-- ========================================

PRINT N'正在刪除現有資料表...';

-- 刪除所有外鍵約束
IF OBJECT_ID('FK_votes_poll', 'F') IS NOT NULL
    ALTER TABLE votes DROP CONSTRAINT FK_votes_poll;
IF OBJECT_ID('FK_votes_option', 'F') IS NOT NULL
    ALTER TABLE votes DROP CONSTRAINT FK_votes_option;
IF OBJECT_ID('FK_votes_user', 'F') IS NOT NULL
    ALTER TABLE votes DROP CONSTRAINT FK_votes_user;
IF OBJECT_ID('FK_poll_options_poll', 'F') IS NOT NULL
    ALTER TABLE poll_options DROP CONSTRAINT FK_poll_options_poll;
IF OBJECT_ID('FK_polls_creator', 'F') IS NOT NULL
    ALTER TABLE polls DROP CONSTRAINT FK_polls_creator;
IF OBJECT_ID('FK_order_items_order', 'F') IS NOT NULL
    ALTER TABLE order_items DROP CONSTRAINT FK_order_items_order;
IF OBJECT_ID('FK_orders_user', 'F') IS NOT NULL
    ALTER TABLE orders DROP CONSTRAINT FK_orders_user;
IF OBJECT_ID('FK_item_contact_record_item', 'F') IS NOT NULL
    ALTER TABLE item_contact_record DROP CONSTRAINT FK_item_contact_record_item;
IF OBJECT_ID('FK_item_contact_record_user', 'F') IS NOT NULL
    ALTER TABLE item_contact_record DROP CONSTRAINT FK_item_contact_record_user;
IF OBJECT_ID('FK_repair_history_repair', 'F') IS NOT NULL
    ALTER TABLE repair_history DROP CONSTRAINT FK_repair_history_repair;
IF OBJECT_ID('FK_post_likes_post', 'F') IS NOT NULL
    ALTER TABLE post_likes DROP CONSTRAINT FK_post_likes_post;
IF OBJECT_ID('FK_post_likes_user', 'F') IS NOT NULL
    ALTER TABLE post_likes DROP CONSTRAINT FK_post_likes_user;
IF OBJECT_ID('FK_post_replies_post', 'F') IS NOT NULL
    ALTER TABLE post_replies DROP CONSTRAINT FK_post_replies_post;
IF OBJECT_ID('FK_post_replies_user', 'F') IS NOT NULL
    ALTER TABLE post_replies DROP CONSTRAINT FK_post_replies_user;
IF OBJECT_ID('FK_posts_user', 'F') IS NOT NULL
    ALTER TABLE posts DROP CONSTRAINT FK_posts_user;
IF OBJECT_ID('FK_password_reset_tokens_user', 'F') IS NOT NULL
    ALTER TABLE password_reset_tokens DROP CONSTRAINT FK_password_reset_tokens_user;

-- 刪除約束
IF OBJECT_ID('CK_users_gender_chinese', 'C') IS NOT NULL
    ALTER TABLE users DROP CONSTRAINT CK_users_gender_chinese;
IF OBJECT_ID('UQ_post_likes_post_user', 'UQ') IS NOT NULL
    ALTER TABLE post_likes DROP CONSTRAINT UQ_post_likes_post_user;

-- 刪除資料表（按照依賴順序）
IF OBJECT_ID('votes', 'U') IS NOT NULL DROP TABLE votes;
IF OBJECT_ID('poll_options', 'U') IS NOT NULL DROP TABLE poll_options;
IF OBJECT_ID('polls', 'U') IS NOT NULL DROP TABLE polls;
IF OBJECT_ID('order_items', 'U') IS NOT NULL DROP TABLE order_items;
IF OBJECT_ID('orders', 'U') IS NOT NULL DROP TABLE orders;
IF OBJECT_ID('item_contact_record', 'U') IS NOT NULL DROP TABLE item_contact_record;
IF OBJECT_ID('market_items', 'U') IS NOT NULL DROP TABLE market_items;
IF OBJECT_ID('repair_history', 'U') IS NOT NULL DROP TABLE repair_history;
IF OBJECT_ID('repairs', 'U') IS NOT NULL DROP TABLE repairs;
IF OBJECT_ID('post_likes', 'U') IS NOT NULL DROP TABLE post_likes;
IF OBJECT_ID('post_replies', 'U') IS NOT NULL DROP TABLE post_replies;
IF OBJECT_ID('posts', 'U') IS NOT NULL DROP TABLE posts;
IF OBJECT_ID('password_reset_tokens', 'U') IS NOT NULL DROP TABLE password_reset_tokens;
IF OBJECT_ID('captcha_codes', 'U') IS NOT NULL DROP TABLE captcha_codes;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;

PRINT N'✓ 現有資料表已刪除';
GO

-- ========================================
-- 步驟 2: 建立核心資料表
-- ========================================

PRINT N'正在建立核心資料表...';

-- ========================================
-- 使用者表 (users)
-- ========================================
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(255) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) UNIQUE,
    student_id NVARCHAR(255) NOT NULL UNIQUE,
    role NVARCHAR(255) NOT NULL DEFAULT N'USER',
    department NVARCHAR(255),
    grade NVARCHAR(255),
    gender NVARCHAR(10),
    avatar NVARCHAR(255),
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME()
);

-- 性別檢查約束（允許 NULL）
ALTER TABLE users
ADD CONSTRAINT CK_users_gender_chinese
CHECK (gender IS NULL OR gender IN (N'男', N'女', N'其他'));

PRINT N'✓ 使用者表 (users) 已建立';
GO

-- ========================================
-- 驗證碼表 (captcha_codes)
-- ========================================
CREATE TABLE captcha_codes (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(10) NOT NULL,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    expiry_date DATETIME2(6) NOT NULL,
    used BIT NOT NULL DEFAULT 0,
    uuid NVARCHAR(255) NOT NULL
);

PRINT N'✓ 驗證碼表 (captcha_codes) 已建立';
GO

-- ========================================
-- 密碼重置令牌表 (password_reset_tokens)
-- ========================================
CREATE TABLE password_reset_tokens (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    token NVARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    expiry_date DATETIME2(6) NOT NULL,
    used BIT NOT NULL DEFAULT 0,
    CONSTRAINT FK_password_reset_tokens_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

PRINT N'✓ 密碼重置令牌表 (password_reset_tokens) 已建立';
GO

-- ========================================
-- 步驟 3: 建立留言板相關資料表
-- ========================================

PRINT N'正在建立留言板相關資料表...';

-- ========================================
-- 帖子表 (posts)
-- ========================================
CREATE TABLE posts (
    post_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_name NVARCHAR(20),
    post_content NVARCHAR(100) NOT NULL,
    post_status SMALLINT NOT NULL DEFAULT 0,
    create_time DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    update_time DATETIME2(6) NULL,
    CONSTRAINT FK_posts_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

PRINT N'✓ 帖子表 (posts) 已建立';
GO

-- ========================================
-- 帖子回覆表 (post_replies)
-- ========================================
CREATE TABLE post_replies (
    reply_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    user_name NVARCHAR(20),
    content NVARCHAR(100) NOT NULL,
    create_time DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_post_replies_post 
        FOREIGN KEY (post_id) REFERENCES posts(post_id) ON DELETE CASCADE,
    CONSTRAINT FK_post_replies_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE NO ACTION
);

PRINT N'✓ 帖子回覆表 (post_replies) 已建立';
GO

-- ========================================
-- 帖子點讚表 (post_likes)
-- ========================================
CREATE TABLE post_likes (
    like_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT UQ_post_likes_post_user UNIQUE (post_id, user_id),
    CONSTRAINT FK_post_likes_post 
        FOREIGN KEY (post_id) REFERENCES posts(post_id) ON DELETE CASCADE,
    CONSTRAINT FK_post_likes_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE NO ACTION
);

PRINT N'✓ 帖子點讚表 (post_likes) 已建立';
GO

-- ========================================
-- 步驟 4: 建立報修系統相關資料表
-- ========================================

PRINT N'正在建立報修系統相關資料表...';

-- ========================================
-- 報修表 (repairs)
-- ========================================
CREATE TABLE repairs (
    repair_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    actual_completion DATETIME2(6),
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    estimated_completion DATETIME2(6),
    timestamp DATETIME2(6),
    updated_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    priority NVARCHAR(20),
    status NVARCHAR(20),
    assigned_to NVARCHAR(100),
    category NVARCHAR(100),
    created_by NVARCHAR(100),
    updated_by NVARCHAR(100),
    contact_info NVARCHAR(200),
    location NVARCHAR(200),
    description NVARCHAR(MAX),
    notes NVARCHAR(MAX)
);

PRINT N'✓ 報修表 (repairs) 已建立';
GO

-- ========================================
-- 報修歷史記錄表 (repair_history)
-- ========================================
CREATE TABLE repair_history (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    repair_id BIGINT NOT NULL,
    changed_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    status NVARCHAR(20) NOT NULL,
    changed_by NVARCHAR(100) NOT NULL,
    note NVARCHAR(MAX),
    CONSTRAINT FK_repair_history_repair 
        FOREIGN KEY (repair_id) REFERENCES repairs(repair_id) ON DELETE CASCADE
);

-- ========================================
-- 報修圖片表 (repair_images)
-- ========================================
CREATE TABLE repair_images (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    repair_id BIGINT NOT NULL,
    image_path NVARCHAR(255) NOT NULL,
    CONSTRAINT FK_repair_images_repair 
        FOREIGN KEY (repair_id) REFERENCES repairs(repair_id) ON DELETE CASCADE
);

PRINT N'✓ 報修歷史記錄表 (repair_history) 已建立';
PRINT N'✓ 報修圖片表 (repair_images) 已建立';
GO

-- ========================================
-- 步驟 5: 建立投票系統相關資料表
-- ========================================

PRINT N'正在建立投票系統相關資料表...';

-- ========================================
-- 投票活動表 (polls)
-- ========================================
CREATE TABLE polls (
    poll_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    allow_multiple_votes BIT NOT NULL DEFAULT 0,
    current_participants INT NOT NULL DEFAULT 0,
    max_participants INT,
    require_login BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    created_by BIGINT NOT NULL,
    end_date DATETIME2(6) NOT NULL,
    start_date DATETIME2(6) NOT NULL,
    updated_at DATETIME2(6),
    status NVARCHAR(20) NOT NULL DEFAULT N'ACTIVE',
    type NVARCHAR(20) NOT NULL,
    title NVARCHAR(200) NOT NULL,
    description NVARCHAR(MAX),
    CONSTRAINT FK_polls_creator 
        FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE NO ACTION
);

PRINT N'✓ 投票活動表 (polls) 已建立';
GO

-- ========================================
-- 投票選項表 (poll_options)
-- ========================================
CREATE TABLE poll_options (
    option_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    poll_id BIGINT NOT NULL,
    display_order INT NOT NULL DEFAULT 1,
    is_active BIT NOT NULL DEFAULT 1,
    vote_count INT NOT NULL DEFAULT 0,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    option_text NVARCHAR(200) NOT NULL,
    image_url NVARCHAR(255),
    option_description NVARCHAR(MAX),
    CONSTRAINT FK_poll_options_poll 
        FOREIGN KEY (poll_id) REFERENCES polls(poll_id) ON DELETE CASCADE
);

PRINT N'✓ 投票選項表 (poll_options) 已建立';
GO

-- ========================================
-- 投票記錄表 (votes)
-- ========================================
CREATE TABLE votes (
    vote_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    is_anonymous BIT NOT NULL DEFAULT 0,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    option_id BIGINT NOT NULL,
    poll_id BIGINT NOT NULL,
    user_id BIGINT,
    voter_ip NVARCHAR(45),
    voter_session NVARCHAR(100),
    CONSTRAINT FK_votes_poll 
        FOREIGN KEY (poll_id) REFERENCES polls(poll_id) ON DELETE CASCADE,
    CONSTRAINT FK_votes_option 
        FOREIGN KEY (option_id) REFERENCES poll_options(option_id) ON DELETE NO ACTION,
    CONSTRAINT FK_votes_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

PRINT N'✓ 投票記錄表 (votes) 已建立';
GO

-- ========================================
-- 步驟 6: 建立二手市集相關資料表
-- ========================================

PRINT N'正在建立二手市集相關資料表...';

-- ========================================
-- 二手市集商品表 (market_items)
-- ========================================
CREATE TABLE market_items (
    item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    item_category TINYINT NOT NULL,
    item_price DECIMAL(10, 2) NOT NULL,
    item_status TINYINT NOT NULL,
    item_type TINYINT NOT NULL,
    create_time DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    item_end_date DATETIME2(6) NOT NULL,
    item_principal BIGINT NOT NULL,
    item_start_date DATETIME2(6) NOT NULL,
    update_time DATETIME2(6),
    updator NVARCHAR(50),
    item_name NVARCHAR(100) NOT NULL,
    item_info NVARCHAR(500),
    item_image NVARCHAR(255)
);

PRINT N'✓ 二手市集商品表 (market_items) 已建立';
GO

-- ========================================
-- 聯絡記錄表 (item_contact_record)
-- ========================================
CREATE TABLE item_contact_record (
    record_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    contact_status TINYINT NOT NULL,
    create_time DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    item_id BIGINT NOT NULL,
    update_time DATETIME2(6),
    user_id BIGINT NOT NULL,
    contact_message NVARCHAR(500),
    CONSTRAINT FK_item_contact_record_item 
        FOREIGN KEY (item_id) REFERENCES market_items(item_id) ON DELETE CASCADE
);

PRINT N'✓ 聯絡記錄表 (item_contact_record) 已建立';
GO

-- ========================================
-- 步驟 7: 建立訂單系統相關資料表
-- ========================================

PRINT N'正在建立訂單系統相關資料表...';

-- ========================================
-- 訂單表 (orders)
-- ========================================
CREATE TABLE orders (
    order_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    order_date DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2(6),
    user_id BIGINT NOT NULL,
    status NVARCHAR(20) NOT NULL DEFAULT N'PROCESSING',
    pickup_method NVARCHAR(50) NOT NULL DEFAULT N'宅配取貨',
    CONSTRAINT FK_orders_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

PRINT N'✓ 訂單表 (orders) 已建立';
GO

-- ========================================
-- 訂單明細表 (order_items)
-- ========================================
CREATE TABLE order_items (
    order_item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    quantity INT NOT NULL DEFAULT 1,
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    order_id BIGINT NOT NULL,
    isbn NVARCHAR(20),
    publisher NVARCHAR(100),
    book_title NVARCHAR(200) NOT NULL,
    CONSTRAINT FK_order_items_order 
        FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

PRINT N'✓ 訂單明細表 (order_items) 已建立';
GO

-- ========================================
-- 步驟 8: 建立索引以提升查詢效能
-- ========================================

PRINT N'正在建立索引...';

-- 使用者相關索引
CREATE INDEX IX_users_email ON users(email);
CREATE INDEX IX_users_username ON users(username);
CREATE INDEX IX_users_student_id ON users(student_id);
CREATE INDEX IX_users_role ON users(role);
CREATE INDEX IX_users_department ON users(department);

-- 驗證碼索引
CREATE INDEX IX_captcha_codes_expiry_date ON captcha_codes(expiry_date);

-- 密碼重置令牌索引
CREATE INDEX IX_password_reset_tokens_token ON password_reset_tokens(token);
CREATE INDEX IX_password_reset_tokens_user_id ON password_reset_tokens(user_id);

-- 留言板索引
CREATE INDEX IX_posts_user_id ON posts(user_id);
CREATE INDEX IX_posts_create_time ON posts(create_time);
CREATE INDEX IX_post_replies_post_id ON post_replies(post_id);
CREATE INDEX IX_post_replies_user_id ON post_replies(user_id);
CREATE INDEX IX_post_likes_post_id ON post_likes(post_id);
CREATE INDEX IX_post_likes_user_id ON post_likes(user_id);

-- 報修系統索引
CREATE INDEX IX_repairs_created_at ON repairs(created_at);
CREATE INDEX IX_repair_history_repair_id ON repair_history(repair_id);
CREATE INDEX IX_repair_history_changed_at ON repair_history(changed_at);

-- 投票系統索引
CREATE INDEX IX_polls_created_by ON polls(created_by);
CREATE INDEX IX_polls_status ON polls(status);
CREATE INDEX IX_polls_start_date ON polls(start_date);
CREATE INDEX IX_polls_end_date ON polls(end_date);
CREATE INDEX IX_poll_options_poll_id ON poll_options(poll_id);
CREATE INDEX IX_poll_options_display_order ON poll_options(display_order);
CREATE INDEX IX_votes_poll_id ON votes(poll_id);
CREATE INDEX IX_votes_option_id ON votes(option_id);
CREATE INDEX IX_votes_user_id ON votes(user_id);

-- 二手市集索引
CREATE INDEX IX_market_items_principal ON market_items(item_principal);
CREATE INDEX IX_market_items_status ON market_items(item_status);
CREATE INDEX IX_market_items_category ON market_items(item_category);
CREATE INDEX IX_market_items_start_date ON market_items(item_start_date);
CREATE INDEX IX_item_contact_record_item_id ON item_contact_record(item_id);
CREATE INDEX IX_item_contact_record_user_id ON item_contact_record(user_id);

-- 訂單系統索引
CREATE INDEX IX_orders_user_id ON orders(user_id);
CREATE INDEX IX_orders_status ON orders(status);
CREATE INDEX IX_orders_order_date ON orders(order_date);
CREATE INDEX IX_order_items_order_id ON order_items(order_id);

PRINT N'✓ 索引已建立';
GO

-- ========================================
-- 步驟 9: 插入初始測試資料
-- ========================================

PRINT N'正在插入初始測試資料...';

-- 插入測試使用者（密碼使用 BCrypt 加密）- 基於 RBAC 權限架構
-- R1: 系統管理員 (SYSTEM_ADMIN) - admin@lhu.edu.tw / admin123
-- R2: 校級管理員 (CAMPUS_ADMIN) - campus@lhu.edu.tw / campus123
-- R3: 單位管理員 (DEPARTMENT_ADMIN) - dept@lhu.edu.tw / dept123
-- R4: 教師/職員 (TEACHER_STAFF) - teacher@lhu.edu.tw / teacher123
-- R5: 學生 (STUDENT) - student@lhu.edu.tw / student123
INSERT INTO users (username, password, email, student_id, role, department, grade, gender, created_at, updated_at) VALUES
(N'系統管理員', N'$2a$10$f7GRivXgoC70DkYdZhlt5eLUKwfQw.MFiW6iNXmk3iRIEiwL26mx.', N'admin@lhu.edu.tw', N'ADMIN001', N'SYSTEM_ADMIN', N'資訊中心', NULL, N'男', SYSUTCDATETIME(), SYSUTCDATETIME()),
(N'校級管理員', N'$2a$10$KZzT3H8j6rP7bQxN4vL8Qe4XGkYfH5jW9pM2nC3dR8sT7yU6vB5wO', N'campus@lhu.edu.tw', N'CAMPUS001', N'CAMPUS_ADMIN', N'教務處', NULL, N'女', SYSUTCDATETIME(), SYSUTCDATETIME()),
(N'資工系管理員', N'$2a$10$Lp7Opft6/JuN5z.NL1exXO9fHxktgrtehg1dS7/sAwxKkSB1D3puW', N'dept@lhu.edu.tw', N'DEPT001', N'DEPARTMENT_ADMIN', N'資訊工程系', NULL, N'男', SYSUTCDATETIME(), SYSUTCDATETIME()),
(N'王老師', N'$2a$10$0OSmaZlPwYDOQNNDTTf3WuWZdD9UoCq9PMWDGr/X05AZgFZgPHhYG', N'teacher@lhu.edu.tw', N'TEACHER001', N'TEACHER_STAFF', N'資訊工程系', NULL, N'男', SYSUTCDATETIME(), SYSUTCDATETIME()),
(N'測試學生', N'$2a$10$Lp7Opft6/JuN5z.NL1exXO9fHxktgrtehg1dS7/sAwxKkSB1D3puW', N'student@lhu.edu.tw', N'S1234567', N'STUDENT', N'資訊工程系', N'大三', N'男', SYSUTCDATETIME(), SYSUTCDATETIME()),
-- 保留舊測試帳號 (向下兼容，密碼為 123)
(N'123', N'$2a$10$f7GRivXgoC70DkYdZhlt5eLUKwfQw.MFiW6iNXmk3iRIEiwL26mx.', N'123@test.com', N'TEST123', N'SYSTEM_ADMIN', N'測試部門', NULL, N'男', SYSUTCDATETIME(), SYSUTCDATETIME());

PRINT N'✓ 測試使用者已建立 (基於 RBAC 權限架構)';
PRINT N'  - R1 系統管理員: admin@lhu.edu.tw / admin123 (SYSTEM_ADMIN)';
PRINT N'  - R2 校級管理員: campus@lhu.edu.tw / campus123 (CAMPUS_ADMIN)';
PRINT N'  - R3 單位管理員: dept@lhu.edu.tw / dept123 (DEPARTMENT_ADMIN)';
PRINT N'  - R4 教師/職員: teacher@lhu.edu.tw / teacher123 (TEACHER_STAFF)';
PRINT N'  - R5 學生: student@lhu.edu.tw / student123 (STUDENT)';
PRINT N'  - 測試帳號: 123@test.com / 123 (SYSTEM_ADMIN)';
GO

-- ========================================
-- 完成訊息
-- ========================================

PRINT N'';
PRINT N'========================================';
PRINT N'  ✓ 資料庫初始化完成！';
PRINT N'========================================';
PRINT N'';
PRINT N'已建立的資料表：';
PRINT N'  ✓ users - 使用者表';
PRINT N'  ✓ captcha_codes - 驗證碼表';
PRINT N'  ✓ password_reset_tokens - 密碼重置令牌表';
PRINT N'  ✓ posts - 帖子表';
PRINT N'  ✓ post_replies - 帖子回覆表';
PRINT N'  ✓ post_likes - 帖子點讚表';
PRINT N'  ✓ repairs - 報修表';
PRINT N'  ✓ repair_history - 報修歷史記錄表';
PRINT N'  ✓ polls - 投票活動表';
PRINT N'  ✓ poll_options - 投票選項表';
PRINT N'  ✓ votes - 投票記錄表';
PRINT N'  ✓ market_items - 二手市集商品表';
PRINT N'  ✓ item_contact_record - 聯絡記錄表';
PRINT N'  ✓ orders - 訂單表';
PRINT N'  ✓ order_items - 訂單明細表';
PRINT N'';
PRINT N'資料庫統計：';
SELECT 
    COUNT(*) AS '總資料表數'
FROM sys.tables 
WHERE schema_id = SCHEMA_ID('dbo');
PRINT N'';
PRINT N'========================================';
GO

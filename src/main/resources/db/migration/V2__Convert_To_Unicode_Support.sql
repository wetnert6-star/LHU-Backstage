-- =====================================================
-- 資料庫 Unicode 支援遷移腳本
-- 版本: V2
-- 描述: 將所有字符串字段轉換為 NVARCHAR 以支持 Unicode
-- 創建日期: 2025-01-09
-- =====================================================

-- 1. 轉換 repairs 表字段為 NVARCHAR
ALTER TABLE repairs ALTER COLUMN category NVARCHAR(100);
ALTER TABLE repairs ALTER COLUMN location NVARCHAR(200);
ALTER TABLE repairs ALTER COLUMN description NVARCHAR(MAX);
ALTER TABLE repairs ALTER COLUMN contact_info NVARCHAR(200);
ALTER TABLE repairs ALTER COLUMN assigned_to NVARCHAR(100);
ALTER TABLE repairs ALTER COLUMN created_by NVARCHAR(100);
ALTER TABLE repairs ALTER COLUMN updated_by NVARCHAR(100);
ALTER TABLE repairs ALTER COLUMN notes NVARCHAR(MAX);

-- 2. 轉換 users 表字段為 NVARCHAR
ALTER TABLE users ALTER COLUMN username NVARCHAR(255);
ALTER TABLE users ALTER COLUMN email NVARCHAR(255);
ALTER TABLE users ALTER COLUMN student_id NVARCHAR(255);
ALTER TABLE users ALTER COLUMN real_name NVARCHAR(255);
ALTER TABLE users ALTER COLUMN department NVARCHAR(255);
ALTER TABLE users ALTER COLUMN grade NVARCHAR(255);
ALTER TABLE users ALTER COLUMN avatar NVARCHAR(255);

-- 3. 轉換 posts 表字段為 NVARCHAR
ALTER TABLE posts ALTER COLUMN user_name NVARCHAR(20);
ALTER TABLE posts ALTER COLUMN post_content NVARCHAR(100);

-- 4. 轉換 post_replies 表字段為 NVARCHAR
ALTER TABLE post_replies ALTER COLUMN user_name NVARCHAR(20);
ALTER TABLE post_replies ALTER COLUMN content NVARCHAR(100);

-- 5. 轉換 polls 表字段為 NVARCHAR
ALTER TABLE polls ALTER COLUMN title NVARCHAR(200);
ALTER TABLE polls ALTER COLUMN description NVARCHAR(MAX);

-- 6. 轉換 poll_options 表字段為 NVARCHAR
ALTER TABLE poll_options ALTER COLUMN option_text NVARCHAR(200);
ALTER TABLE poll_options ALTER COLUMN image_url NVARCHAR(255);
ALTER TABLE poll_options ALTER COLUMN option_description NVARCHAR(MAX);

-- 7. 轉換 order_items 表字段為 NVARCHAR
ALTER TABLE order_items ALTER COLUMN book_title NVARCHAR(200);
ALTER TABLE order_items ALTER COLUMN isbn NVARCHAR(20);
ALTER TABLE order_items ALTER COLUMN publisher NVARCHAR(100);

-- 8. 轉換 orders 表字段為 NVARCHAR
ALTER TABLE orders ALTER COLUMN pickup_method NVARCHAR(50);

-- 9. 轉換 market_items 表字段為 NVARCHAR
ALTER TABLE market_items ALTER COLUMN item_name NVARCHAR(100);
ALTER TABLE market_items ALTER COLUMN item_info NVARCHAR(500);
ALTER TABLE market_items ALTER COLUMN item_image NVARCHAR(255);
ALTER TABLE market_items ALTER COLUMN updator NVARCHAR(50);

-- 10. 轉換 item_contact_record 表字段為 NVARCHAR
ALTER TABLE item_contact_record ALTER COLUMN contact_message NVARCHAR(500);

-- 11. 轉換 sys_user 表字段為 NVARCHAR
ALTER TABLE sys_user ALTER COLUMN user_account NVARCHAR(50);
ALTER TABLE sys_user ALTER COLUMN user_name NVARCHAR(50);
ALTER TABLE sys_user ALTER COLUMN nick_name NVARCHAR(50);
ALTER TABLE sys_user ALTER COLUMN phone NVARCHAR(20);
ALTER TABLE sys_user ALTER COLUMN email NVARCHAR(100);
ALTER TABLE sys_user ALTER COLUMN create_by NVARCHAR(50);
ALTER TABLE sys_user ALTER COLUMN update_by NVARCHAR(50);

-- 12. 轉換 repair_history 表字段為 NVARCHAR
ALTER TABLE repair_history ALTER COLUMN changed_by NVARCHAR(100);
ALTER TABLE repair_history ALTER COLUMN note NVARCHAR(MAX);

-- 13. 轉換其他相關字段
ALTER TABLE captcha_codes ALTER COLUMN uuid NVARCHAR(255);
ALTER TABLE captcha_codes ALTER COLUMN code NVARCHAR(10);

ALTER TABLE password_reset_tokens ALTER COLUMN token NVARCHAR(255);

ALTER TABLE repair_images ALTER COLUMN image_path NVARCHAR(255);

ALTER TABLE votes ALTER COLUMN voter_ip NVARCHAR(45);
ALTER TABLE votes ALTER COLUMN voter_session NVARCHAR(100);

-- 完成訊息
PRINT '資料庫 Unicode 支援遷移完成！';
PRINT '所有字符串字段已轉換為 NVARCHAR 類型。';

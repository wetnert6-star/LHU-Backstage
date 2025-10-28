package com.example.lhubackend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

/**
 * 完整版 Unicode 修復控制器
 * 警告：這是一次性使用的控制器，執行後應該刪除
 */
@RestController
@RequestMapping("/api/admin")
public class UnicodeFixController {

    @Autowired
    private DataSource dataSource;

    @PostMapping("/fix-unicode-complete")
    public ResponseEntity<String> fixUnicodeEncodingComplete() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            StringBuilder result = new StringBuilder("完整 Unicode 編碼修復執行結果：\n\n");
            
            // 修復 repairs 表
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN category NVARCHAR(100)");
                result.append("✅ repairs.category -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.category 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN location NVARCHAR(200)");
                result.append("✅ repairs.location -> NVARCHAR(200)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.location 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN description NVARCHAR(MAX)");
                result.append("✅ repairs.description -> NVARCHAR(MAX)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.description 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN contact_info NVARCHAR(200)");
                result.append("✅ repairs.contact_info -> NVARCHAR(200)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.contact_info 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN created_by NVARCHAR(100)");
                result.append("✅ repairs.created_by -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.created_by 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN updated_by NVARCHAR(100)");
                result.append("✅ repairs.updated_by -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.updated_by 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN notes NVARCHAR(MAX)");
                result.append("✅ repairs.notes -> NVARCHAR(MAX)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.notes 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN assigned_to NVARCHAR(100)");
                result.append("✅ repairs.assigned_to -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.assigned_to 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 修復 users 表
            try {
                statement.execute("ALTER TABLE users ALTER COLUMN real_name NVARCHAR(255)");
                result.append("✅ users.real_name -> NVARCHAR(255)\n");
            } catch (Exception e) {
                result.append("⚠️ users.real_name 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE users ALTER COLUMN department NVARCHAR(255)");
                result.append("✅ users.department -> NVARCHAR(255)\n");
            } catch (Exception e) {
                result.append("⚠️ users.department 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE users ALTER COLUMN grade NVARCHAR(255)");
                result.append("✅ users.grade -> NVARCHAR(255)\n");
            } catch (Exception e) {
                result.append("⚠️ users.grade 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                // 先刪除舊約束條件
                statement.execute("ALTER TABLE users DROP CONSTRAINT CK__users__gender__0A688BB1");
                statement.execute("ALTER TABLE users ALTER COLUMN gender NVARCHAR(10)");
                statement.execute("ALTER TABLE users ADD CONSTRAINT CK_users_gender_chinese CHECK (gender IS NULL OR gender IN (N'男', N'女', N'其他'))");
                result.append("✅ users.gender -> NVARCHAR(10) with Chinese constraints (男/女/其他)\n");
            } catch (Exception e) {
                result.append("⚠️ users.gender 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 修復 posts 表
            try {
                statement.execute("ALTER TABLE posts ALTER COLUMN post_content NVARCHAR(500)");
                result.append("✅ posts.post_content -> NVARCHAR(500)\n");
            } catch (Exception e) {
                result.append("⚠️ posts.post_content 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            try {
                statement.execute("ALTER TABLE posts ALTER COLUMN user_name NVARCHAR(100)");
                result.append("✅ posts.user_name -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("⚠️ posts.user_name 已經是正確格式或修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 修復 posts 表的問號資料
            try {
                statement.execute("UPDATE posts SET user_name = N'系統管理員' WHERE user_name LIKE '%?%' OR user_name = '?????' OR user_name IS NULL");
                result.append("✅ posts.user_name 問號資料已修復為 '系統管理員'\n");
            } catch (Exception e) {
                result.append("⚠️ posts.user_name 資料修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 修復 orders 表（訂單）
            try {
                statement.execute("ALTER TABLE orders ALTER COLUMN pickup_method NVARCHAR(100)");
                result.append("✅ orders.pickup_method -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("ℹ️ orders.pickup_method 不存在或已經是正確格式\n");
            }
            
            // 修復 market_items 表（市集商品）
            try {
                statement.execute("ALTER TABLE market_items ALTER COLUMN item_name NVARCHAR(100)");
                result.append("✅ market_items.item_name -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("ℹ️ market_items.item_name 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE market_items ALTER COLUMN item_info NVARCHAR(500)");
                result.append("✅ market_items.item_info -> NVARCHAR(500)\n");
            } catch (Exception e) {
                result.append("ℹ️ market_items.item_info 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE market_items ALTER COLUMN updator NVARCHAR(50)");
                result.append("✅ market_items.updator -> NVARCHAR(50)\n");
            } catch (Exception e) {
                result.append("ℹ️ market_items.updator 不存在或已經是正確格式\n");
            }
            
            // 修復 item_contact_record 表（聯繫記錄）
            try {
                statement.execute("ALTER TABLE item_contact_record ALTER COLUMN contact_message NVARCHAR(500)");
                result.append("✅ item_contact_record.contact_message -> NVARCHAR(500)\n");
            } catch (Exception e) {
                result.append("ℹ️ item_contact_record.contact_message 不存在或已經是正確格式\n");
            }
            
            // 修復 order_items 表（訂單項目）
            try {
                statement.execute("ALTER TABLE order_items ALTER COLUMN book_title NVARCHAR(200)");
                result.append("✅ order_items.book_title -> NVARCHAR(200)\n");
            } catch (Exception e) {
                result.append("ℹ️ order_items.book_title 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE order_items ALTER COLUMN publisher NVARCHAR(100)");
                result.append("✅ order_items.publisher -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("ℹ️ order_items.publisher 不存在或已經是正確格式\n");
            }
            
            // 修復 polls 表（投票）
            try {
                statement.execute("ALTER TABLE polls ALTER COLUMN title NVARCHAR(200)");
                result.append("✅ polls.title -> NVARCHAR(200)\n");
            } catch (Exception e) {
                result.append("ℹ️ polls.title 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE polls ALTER COLUMN description NTEXT");
                result.append("✅ polls.description -> NTEXT\n");
            } catch (Exception e) {
                result.append("ℹ️ polls.description 不存在或已經是正確格式\n");
            }
            
            // 修復 poll_options 表（投票選項）
            try {
                statement.execute("ALTER TABLE poll_options ALTER COLUMN option_text NVARCHAR(200)");
                result.append("✅ poll_options.option_text -> NVARCHAR(200)\n");
            } catch (Exception e) {
                result.append("ℹ️ poll_options.option_text 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE poll_options ALTER COLUMN option_description NTEXT");
                result.append("✅ poll_options.option_description -> NTEXT\n");
            } catch (Exception e) {
                result.append("ℹ️ poll_options.option_description 不存在或已經是正確格式\n");
            }
            
            // 修復 post_replies 表（留言回覆）
            try {
                statement.execute("ALTER TABLE post_replies ALTER COLUMN content NVARCHAR(500)");
                result.append("✅ post_replies.content -> NVARCHAR(500)\n");
            } catch (Exception e) {
                result.append("ℹ️ post_replies.content 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE post_replies ALTER COLUMN user_name NVARCHAR(100)");
                result.append("✅ post_replies.user_name -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("ℹ️ post_replies.user_name 不存在或已經是正確格式\n");
            }
            
            // 修復 repair_history 表（維修歷史）
            try {
                statement.execute("ALTER TABLE repair_history ALTER COLUMN changed_by NVARCHAR(100)");
                result.append("✅ repair_history.changed_by -> NVARCHAR(100)\n");
            } catch (Exception e) {
                result.append("ℹ️ repair_history.changed_by 不存在或已經是正確格式\n");
            }
            
            try {
                statement.execute("ALTER TABLE repair_history ALTER COLUMN note NTEXT");
                result.append("✅ repair_history.note -> NTEXT\n");
            } catch (Exception e) {
                result.append("ℹ️ repair_history.note 不存在或已經是正確格式\n");
            }
            
            // 修復 repairs 表的問號資料
            try {
                statement.execute("UPDATE repairs SET created_by = N'系統用戶' WHERE created_by LIKE '%?%' OR created_by IS NULL");
                statement.execute("UPDATE repairs SET updated_by = N'系統用戶' WHERE updated_by LIKE '%?%' OR updated_by IS NULL");
                result.append("✅ repairs 表問號資料已修復\n");
            } catch (Exception e) {
                result.append("⚠️ repairs 表資料修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            result.append("\n🎉 完整 Unicode 編碼修復完成！");
            result.append("\n📊 包含表格: repairs, users, posts, market_items, polls, order_items, post_replies, repair_history 等");
            result.append("\n🔧 包含資料修復: posts.user_name, repairs.created_by/updated_by 問號資料");
            result.append("\n📝 建議：修復完成後請刪除此控制器以確保安全性。");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("修復失敗：" + e.getMessage());
        }
    }

    @PostMapping("/fix-user-schema")
    public ResponseEntity<String> fixUserSchemaStructure() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            StringBuilder result = new StringBuilder("用戶表結構重構執行結果：\n\n");
            
            // 1. 檢查並修復 username 欄位為 NVARCHAR
            try {
                statement.execute("ALTER TABLE users ALTER COLUMN username NVARCHAR(255) NOT NULL");
                result.append("✅ users.username -> NVARCHAR(255) NOT NULL\n");
            } catch (Exception e) {
                result.append("⚠️ users.username 已經是正確格式: ").append(e.getMessage()).append("\n");
            }
            
            // 2. 確保 student_id 欄位存在且為 NVARCHAR
            try {
                statement.execute("ALTER TABLE users ALTER COLUMN student_id NVARCHAR(255) NOT NULL");
                result.append("✅ users.student_id -> NVARCHAR(255) NOT NULL\n");
            } catch (Exception e) {
                result.append("⚠️ users.student_id 已經是正確格式: ").append(e.getMessage()).append("\n");
            }
            
            // 3. 檢查是否存在 real_name 欄位，如果存在則刪除
            try {
                statement.execute("SELECT real_name FROM users WHERE 1=0");
                // 如果上面的查詢成功，說明欄位存在，需要刪除
                statement.execute("ALTER TABLE users DROP COLUMN real_name");
                result.append("✅ 已刪除廢棄的 users.real_name 欄位\n");
            } catch (Exception e) {
                result.append("ℹ️ users.real_name 欄位不存在（已正確移除）\n");
            }
            
            // 4. 修復可能存在的資料不一致問題
            try {
                // 確保所有用戶都有 student_id
                statement.execute("UPDATE users SET student_id = 'USER' + CAST(id AS VARCHAR(10)) WHERE student_id IS NULL OR student_id = ''");
                result.append("✅ 修復了缺少 student_id 的用戶記錄\n");
            } catch (Exception e) {
                result.append("⚠️ student_id 資料修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 5. 確保 username 不為空
            try {
                statement.execute("UPDATE users SET username = N'用戶' + CAST(id AS NVARCHAR(10)) WHERE username IS NULL OR username = ''");
                result.append("✅ 修復了缺少 username 的用戶記錄\n");
            } catch (Exception e) {
                result.append("⚠️ username 資料修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 6. 顯示當前用戶表結構
            result.append("\n📋 當前用戶表結構：\n");
            try {
                var rs = statement.executeQuery("SELECT id, username, student_id, email FROM users ORDER BY id");
                while (rs.next()) {
                    result.append(String.format("  ID: %d, 姓名: %s, 學號: %s, Email: %s\n", 
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("student_id"),
                        rs.getString("email")
                    ));
                }
            } catch (Exception e) {
                result.append("⚠️ 無法顯示用戶資料: ").append(e.getMessage()).append("\n");
            }
            
            result.append("\n🎉 用戶表結構重構完成！");
            result.append("\n📝 新結構：username(姓名) + student_id(學號，登入帳號)");
            result.append("\n🔑 登入方式：使用學號登入，顯示姓名");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("用戶表結構重構失敗：" + e.getMessage());
        }
    }

    @PostMapping("/fix-hibernate-ddl-issues")
    public ResponseEntity<String> fixHibernateDdlIssues() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            StringBuilder result = new StringBuilder("Hibernate DDL 問題修復執行結果：\n\n");
            
            // 1. 修復 gender 欄位約束問題
            try {
                // 先刪除舊的中文約束
                statement.execute("ALTER TABLE users DROP CONSTRAINT IF EXISTS CK_users_gender_chinese");
                result.append("✅ 已刪除舊的 gender 約束\n");
                
                // 確保 gender 欄位是 NVARCHAR
                statement.execute("ALTER TABLE users ALTER COLUMN gender NVARCHAR(10)");
                result.append("✅ users.gender -> NVARCHAR(10)\n");
                
                // 重新建立中文約束
                statement.execute("ALTER TABLE users ADD CONSTRAINT CK_users_gender_chinese CHECK (gender IN (N'男', N'女', N'其他'))");
                result.append("✅ 重新建立 gender 中文約束\n");
            } catch (Exception e) {
                result.append("⚠️ Gender 約束修復失敗: ").append(e.getMessage()).append("\n");
            }
            
            // 2. 修復 posts 表 NVARCHAR 問題
            try {
                statement.execute("ALTER TABLE posts ALTER COLUMN post_content NTEXT");
                result.append("✅ posts.post_content -> NTEXT\n");
            } catch (Exception e) {
                result.append("⚠️ posts.post_content 已經是正確格式或修復失敗\n");
            }
            
            // 3. 修復 repairs 表 NVARCHAR 問題
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN description NTEXT");
                result.append("✅ repairs.description -> NTEXT\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.description 已經是正確格式或修復失敗\n");
            }
            
            try {
                statement.execute("ALTER TABLE repairs ALTER COLUMN notes NTEXT");
                result.append("✅ repairs.notes -> NTEXT\n");
            } catch (Exception e) {
                result.append("⚠️ repairs.notes 已經是正確格式或修復失敗\n");
            }
            
            // 4. 修復可能遺留的 real_name 相關問題
            try {
                // 檢查是否還有 real_name 欄位
                statement.execute("SELECT real_name FROM users WHERE 1=0");
                // 如果上面沒有報錯，說明欄位還在，需要刪除
                statement.execute("ALTER TABLE users DROP COLUMN real_name");
                result.append("✅ 已刪除遺留的 real_name 欄位\n");
            } catch (Exception e) {
                result.append("ℹ️ real_name 欄位不存在（正確狀態）\n");
            }
            
            result.append("\n🎉 Hibernate DDL 問題修復完成！");
            result.append("\n🔧 修復項目：gender 約束、NVARCHAR 欄位、遺留欄位清理");
            result.append("\n📝 建議：重新啟動應用程式以確保所有修改生效");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Hibernate DDL 問題修復失敗：" + e.getMessage());
        }
    }

    @PostMapping("/debug-login")
    public ResponseEntity<String> debugLogin() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            StringBuilder result = new StringBuilder("登入調試信息：\n\n");
            
            // 1. 檢查管理員用戶資料
            var rs = statement.executeQuery("SELECT id, username, student_id, email, role, password FROM users WHERE role = 'ADMIN'");
            result.append("=== 管理員用戶資料 ===\n");
            while (rs.next()) {
                result.append(String.format("ID: %d\n", rs.getLong("id")));
                result.append(String.format("姓名: %s\n", rs.getString("username")));
                result.append(String.format("學號: %s\n", rs.getString("student_id")));
                result.append(String.format("Email: %s\n", rs.getString("email")));
                result.append(String.format("角色: %s\n", rs.getString("role")));
                result.append(String.format("密碼長度: %d\n", rs.getString("password").length()));
                result.append("---\n");
            }
            
            // 2. 測試學號查詢
            result.append("\n=== 學號查詢測試 ===\n");
            var rs2 = statement.executeQuery("SELECT COUNT(*) as count FROM users WHERE student_id = 'ADMIN001'");
            if (rs2.next()) {
                result.append(String.format("學號 ADMIN001 查詢結果: %d 筆\n", rs2.getInt("count")));
            }
            
            // 3. 檢查 UserRepository 是否正常工作
            result.append("\n=== Repository 測試 ===\n");
            try {
                // 這裡我們可以注入 UserRepository 來測試
                result.append("需要通過 AuthService 來測試 Repository\n");
            } catch (Exception e) {
                result.append("Repository 測試失敗: " + e.getMessage() + "\n");
            }
            
            result.append("\n🔍 調試建議：\n");
            result.append("1. 確認學號為 ADMIN001\n");
            result.append("2. 確認密碼為 admin123\n");
            result.append("3. 檢查驗證碼是否正確\n");
            result.append("4. 檢查 UserRepository.findByStudentId 方法\n");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("登入調試失敗：" + e.getMessage());
        }
    }
}

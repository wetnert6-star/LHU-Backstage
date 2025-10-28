# 資料庫結構說明文件

## 📋 資料庫概覽

**資料庫名稱**: lhu2  
**字元集**: Unicode (NVARCHAR)  
**時區**: UTC  
**總資料表數**: 15 個

---

## 📊 資料表結構詳細說明

### 1️⃣ 使用者與認證系統

#### users - 使用者表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 使用者 ID | PRIMARY KEY, IDENTITY |
| username | NVARCHAR(255) | 使用者名稱 | UNIQUE, NOT NULL |
| password | NVARCHAR(255) | 密碼 (BCrypt 加密) | NOT NULL |
| email | NVARCHAR(255) | 電子郵件 | UNIQUE |
| student_id | NVARCHAR(255) | 學號 | UNIQUE |
| role | NVARCHAR(255) | 角色 (ADMIN/USER) | NOT NULL, DEFAULT 'USER' |
| department | NVARCHAR(255) | 系所/部門 | NULL |
| grade | NVARCHAR(255) | 年級 | NULL |
| gender | NVARCHAR(10) | 性別 (男/女/其他) | CHECK 約束 |
| avatar | NVARCHAR(255) | 頭像 URL | NULL |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT SYSUTCDATETIME() |
| updated_at | DATETIME2(6) | 更新時間 | NOT NULL, DEFAULT SYSUTCDATETIME() |

**用途**: 儲存系統使用者完整資料，包含學生資訊  
**角色類型**:
- ADMIN (管理員)
- USER (一般使用者)

**索引**: email, username, student_id, role, department

---

#### captcha_codes - 驗證碼表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 驗證碼 ID | PRIMARY KEY, IDENTITY |
| code | NVARCHAR(6) | 驗證碼 | NOT NULL |
| email | NVARCHAR(255) | 接收驗證碼的郵箱 | NOT NULL |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| expires_at | DATETIME2(6) | 過期時間 | NOT NULL |

**用途**: 暫存電子郵件驗證碼  
**索引**: email, expires_at

---

#### password_reset_tokens - 密碼重置令牌表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 令牌 ID | PRIMARY KEY, IDENTITY |
| token | NVARCHAR(255) | 重置令牌 | UNIQUE, NOT NULL |
| user_id | BIGINT | 使用者 ID | FK → users(id) |
| expires_at | DATETIME2(6) | 過期時間 | NOT NULL |
| created_at | DATETIME2(6) | 建立時間 | DEFAULT |

**用途**: 儲存密碼重置請求的令牌  
**外鍵**: user_id → users(id) ON DELETE CASCADE  
**索引**: token, user_id

---

### 2️⃣ 留言板系統

#### posts - 帖子表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| post_id | BIGINT | 帖子 ID | PRIMARY KEY, IDENTITY |
| user_id | BIGINT | 發帖使用者 ID | FK → users(id) |
| post_content | NVARCHAR(100) | 帖子內容 | NOT NULL |
| post_status | SMALLINT | 帖子狀態 | NOT NULL, DEFAULT 0 |
| create_time | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| update_time | DATETIME2(6) | 更新時間 | NULL |

**用途**: 儲存留言板的帖子  
**外鍵**: user_id → users(id) ON DELETE CASCADE  
**索引**: user_id, create_time

---

#### post_replies - 帖子回覆表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 回覆 ID | PRIMARY KEY, IDENTITY |
| post_id | BIGINT | 帖子 ID | FK → posts(post_id) |
| user_id | BIGINT | 回覆使用者 ID | FK → users(id) |
| content | NVARCHAR(MAX) | 回覆內容 | NOT NULL |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |

**用途**: 儲存帖子的回覆  
**外鍵**: 
- post_id → posts(post_id) ON DELETE CASCADE
- user_id → users(id) ON DELETE NO ACTION  
**索引**: post_id, user_id

---

#### post_likes - 帖子點讚表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 點讚 ID | PRIMARY KEY, IDENTITY |
| post_id | BIGINT | 帖子 ID | FK → posts(post_id) |
| user_id | BIGINT | 點讚使用者 ID | FK → users(id) |
| created_at | DATETIME2(6) | 點讚時間 | NOT NULL, DEFAULT |

**用途**: 儲存帖子的點讚記錄，防止重複點讚  
**外鍵**: 
- post_id → posts(post_id) ON DELETE CASCADE
- user_id → users(id) ON DELETE NO ACTION  
**唯一約束**: (post_id, user_id)  
**索引**: post_id, user_id

---

### 3️⃣ 報修系統

#### repairs - 報修表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 報修 ID | PRIMARY KEY, IDENTITY |
| description | NVARCHAR(MAX) | 報修說明 | NULL |
| notes | NVARCHAR(MAX) | 備註 | NULL |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| updated_at | DATETIME2(6) | 更新時間 | NOT NULL, DEFAULT |

**用途**: 儲存報修請求  
**索引**: created_at

---

#### repair_history - 報修歷史記錄表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| id | BIGINT | 歷史記錄 ID | PRIMARY KEY, IDENTITY |
| repair_id | BIGINT | 報修 ID | FK → repairs(id) |
| status | NVARCHAR(20) | 狀態 | NOT NULL |
| changed_at | DATETIME2(6) | 變更時間 | NOT NULL, DEFAULT |
| changed_by | NVARCHAR(100) | 變更人員 | NOT NULL |
| note | NVARCHAR(MAX) | 備註 | NULL |

**用途**: 記錄報修狀態的變更歷史  
**外鍵**: repair_id → repairs(id) ON DELETE CASCADE  
**索引**: repair_id, changed_at

---

### 4️⃣ 投票系統

#### polls - 投票活動表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| poll_id | BIGINT | 投票活動 ID | PRIMARY KEY, IDENTITY |
| title | NVARCHAR(200) | 投票標題 | NOT NULL |
| description | NVARCHAR(MAX) | 投票說明 | NULL |
| type | NVARCHAR(20) | 投票類型 | NOT NULL |
| status | NVARCHAR(20) | 投票狀態 | NOT NULL, DEFAULT 'ACTIVE' |
| start_date | DATETIME2(6) | 開始時間 | NOT NULL |
| end_date | DATETIME2(6) | 結束時間 | NOT NULL |
| max_participants | INT | 最大參與人數 | NULL |
| current_participants | INT | 目前參與人數 | NOT NULL, DEFAULT 0 |
| allow_multiple_votes | BIT | 允許多選 | NOT NULL, DEFAULT 0 |
| require_login | BIT | 需要登入 | NOT NULL, DEFAULT 1 |
| created_by | BIGINT | 建立者 ID | FK → users(id) |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| updated_at | DATETIME2(6) | 更新時間 | NULL |

**用途**: 儲存投票活動  
**投票類型**: 
- STUDENT_PRESIDENT (學生會長選舉)
- FOOD_RATING (校園美食評選)
- ACTIVITY_SURVEY (社團活動調查)
- GENERAL (一般投票)
- SINGLE_CHOICE (單選投票)
- MULTIPLE_CHOICE (多選投票)

**投票狀態**:
- ACTIVE (進行中)
- CLOSED (已結束)
- DRAFT (草稿)

**外鍵**: created_by → users(id) ON DELETE NO ACTION  
**索引**: created_by, status, start_date, end_date

---

#### poll_options - 投票選項表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| option_id | BIGINT | 選項 ID | PRIMARY KEY, IDENTITY |
| poll_id | BIGINT | 投票活動 ID | FK → polls(poll_id) |
| option_text | NVARCHAR(200) | 選項文字 | NOT NULL |
| option_description | NVARCHAR(MAX) | 選項說明 | NULL |
| display_order | INT | 顯示順序 | NOT NULL, DEFAULT 1 |
| vote_count | INT | 得票數 | NOT NULL, DEFAULT 0 |
| is_active | BIT | 是否啟用 | NOT NULL, DEFAULT 1 |
| image_url | NVARCHAR(255) | 圖片網址 | NULL |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |

**用途**: 儲存投票的選項  
**外鍵**: poll_id → polls(poll_id) ON DELETE CASCADE  
**索引**: poll_id, display_order

---

#### votes - 投票記錄表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| vote_id | BIGINT | 投票記錄 ID | PRIMARY KEY, IDENTITY |
| poll_id | BIGINT | 投票活動 ID | FK → polls(poll_id) |
| option_id | BIGINT | 選項 ID | FK → poll_options(option_id) |
| user_id | BIGINT | 投票使用者 ID | FK → users(id) |
| voter_ip | NVARCHAR(45) | 投票者 IP | NULL |
| voter_session | NVARCHAR(100) | 投票者 Session | NULL |
| is_anonymous | BIT | 是否匿名投票 | NOT NULL, DEFAULT 0 |
| created_at | DATETIME2(6) | 投票時間 | NOT NULL, DEFAULT |

**用途**: 記錄每一筆投票  
**外鍵**: 
- poll_id → polls(poll_id) ON DELETE CASCADE
- option_id → poll_options(option_id) ON DELETE NO ACTION
- user_id → users(id) ON DELETE SET NULL  
**索引**: poll_id, option_id, user_id

---

### 5️⃣ 二手市集系統

#### market_items - 二手市集商品表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| item_id | BIGINT | 商品 ID | PRIMARY KEY |
| item_principal | BIGINT | 商品負責人 ID | NOT NULL |
| item_name | NVARCHAR(100) | 商品名稱 | NOT NULL |
| item_type | TINYINT | 商品類型 | NOT NULL |
| item_status | TINYINT | 商品狀態 | NOT NULL |
| item_category | TINYINT | 商品分類 | NOT NULL |
| item_start_date | DATETIME2(6) | 上架時間 | NOT NULL |
| item_end_date | DATETIME2(6) | 下架時間 | NOT NULL |
| item_price | DECIMAL(10,2) | 商品價格 | NOT NULL |
| item_image | NVARCHAR(255) | 商品圖片 | NULL |
| item_info | NVARCHAR(500) | 商品資訊 | NULL |
| create_time | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| update_time | DATETIME2(6) | 更新時間 | NULL |
| updator | NVARCHAR(50) | 更新者 | NULL |

**用途**: 儲存二手市集的商品  
**商品類型**:
- 0: 買東西
- 1: 賣東西

**商品狀態**:
- 0: 拍賣中
- 1: 交易完成
- 2: 交易取消
- 3: 商品下架

**商品分類**:
- 0: 餐券票券
- 1: 數位資訊
- 2: 精品服飾
- 3: 生活家電
- 4: 圖書玩具
- 5: 其他

**索引**: item_principal, item_status, item_category, item_start_date

---

#### item_contact_record - 聯絡記錄表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| record_id | BIGINT | 記錄 ID | PRIMARY KEY |
| item_id | BIGINT | 商品 ID | FK → market_items(item_id) |
| user_id | BIGINT | 使用者 ID | NOT NULL |
| contact_status | TINYINT | 聯絡狀態 | NOT NULL |
| contact_message | NVARCHAR(500) | 聯絡訊息 | NULL |
| create_time | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| update_time | DATETIME2(6) | 更新時間 | NULL |

**用途**: 記錄買賣雙方的聯絡記錄  
**聯絡狀態**:
- 0: 未通知
- 1: 已通知

**外鍵**: item_id → market_items(item_id) ON DELETE CASCADE  
**索引**: item_id, user_id

---

### 6️⃣ 訂單系統

#### orders - 訂單表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| order_id | BIGINT | 訂單 ID | PRIMARY KEY, IDENTITY |
| user_id | BIGINT | 使用者 ID | FK → users(id) |
| order_date | DATETIME2(6) | 訂單日期 | NOT NULL, DEFAULT |
| pickup_method | NVARCHAR(50) | 取貨方式 | NOT NULL, DEFAULT '宅配取貨' |
| status | NVARCHAR(20) | 訂單狀態 | NOT NULL, DEFAULT 'PROCESSING' |
| total_amount | DECIMAL(10,2) | 訂單總金額 | NOT NULL, DEFAULT 0.00 |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |
| updated_at | DATETIME2(6) | 更新時間 | NULL |

**用途**: 儲存使用者訂單  
**訂單狀態**:
- PROCESSING (處理中)
- COMPLETED (已完成)
- CANCELLED (已取消)

**外鍵**: user_id → users(id) ON DELETE CASCADE  
**索引**: user_id, status, order_date

---

#### order_items - 訂單明細表
| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| order_item_id | BIGINT | 明細 ID | PRIMARY KEY, IDENTITY |
| order_id | BIGINT | 訂單 ID | FK → orders(order_id) |
| book_title | NVARCHAR(200) | 書籍標題 | NOT NULL |
| isbn | NVARCHAR(20) | ISBN 碼 | NULL |
| publisher | NVARCHAR(100) | 出版社 | NULL |
| quantity | INT | 數量 | NOT NULL, DEFAULT 1 |
| price | DECIMAL(10,2) | 單價 | NOT NULL, DEFAULT 0.00 |
| created_at | DATETIME2(6) | 建立時間 | NOT NULL, DEFAULT |

**用途**: 儲存訂單的明細項目  
**外鍵**: order_id → orders(order_id) ON DELETE CASCADE  
**索引**: order_id

---

## 🔗 資料表關聯圖

```
users (使用者)
  ├─→ password_reset_tokens (密碼重置令牌)
  ├─→ posts (帖子)
  │    ├─→ post_replies (回覆)
  │    └─→ post_likes (點讚)
  ├─→ polls (投票活動)
  │    ├─→ poll_options (投票選項)
  │    └─→ votes (投票記錄)
  └─→ orders (訂單)
       └─→ order_items (訂單明細)

repairs (報修)
  └─→ repair_history (報修歷史)

market_items (二手商品)
  └─→ item_contact_record (聯絡記錄)
```

---

## 📝 資料型別說明

- **BIGINT**: 64位元整數，用於 ID 和大數值
- **NVARCHAR(n)**: Unicode 字串，支援中文
- **NVARCHAR(MAX)**: 不限長度的 Unicode 文字
- **DATETIME2(6)**: 高精度日期時間（微秒級）
- **DECIMAL(10,2)**: 固定精度的十進位數（適合金額）
- **TINYINT**: 8位元整數（0-255）
- **SMALLINT**: 16位元整數
- **BIT**: 布林值（0/1）

---

## 🔐 預設測試帳號

| 帳號 | 密碼 | 角色 | 學號 | 系所 | 說明 |
|-----|------|------|------|------|------|
| admin | admin123 | ADMIN | - | 資訊管理處 | 管理員測試帳號 |
| user | user123 | USER | - | - | 一般使用者測試帳號 |
| student | student123 | USER | A1234567 | 資訊工程系 | 學生測試帳號 |

**注意**: 密碼已使用 BCrypt 加密儲存

---

## 📌 重要注意事項

1. **字元編碼**: 所有文字欄位使用 NVARCHAR 支援中文
2. **時區處理**: 所有時間戳記使用 UTC 時區（SYSUTCDATETIME()）
3. **外鍵約束**: 使用 ON DELETE CASCADE 或 NO ACTION 確保資料一致性
4. **索引優化**: 在常用查詢欄位建立索引提升效能
5. **預設值**: 大部分時間欄位自動設定為當前時間

---

## 🔄 資料庫維護

### 備份資料庫
```sql
BACKUP DATABASE lhu2 
TO DISK = 'D:\Backup\lhu2_backup.bak'
WITH FORMAT, COMPRESSION;
```

### 查看資料表大小
```sql
SELECT 
    t.name AS '資料表名稱',
    SUM(a.total_pages) * 8 AS '大小(KB)'
FROM sys.tables t
INNER JOIN sys.indexes i ON t.object_id = i.object_id
INNER JOIN sys.partitions p ON i.object_id = p.object_id AND i.index_id = p.index_id
INNER JOIN sys.allocation_units a ON p.partition_id = a.container_id
GROUP BY t.name
ORDER BY SUM(a.total_pages) DESC;
```

### 查看所有外鍵
```sql
SELECT 
    fk.name AS '外鍵名稱',
    tp.name AS '子資料表',
    cp.name AS '子欄位',
    tr.name AS '父資料表',
    cr.name AS '父欄位'
FROM sys.foreign_keys AS fk
INNER JOIN sys.tables AS tp ON fk.parent_object_id = tp.object_id
INNER JOIN sys.tables AS tr ON fk.referenced_object_id = tr.object_id
INNER JOIN sys.foreign_key_columns AS fkc ON fk.object_id = fkc.constraint_object_id
INNER JOIN sys.columns AS cp ON fkc.parent_column_id = cp.column_id AND fkc.parent_object_id = cp.object_id
INNER JOIN sys.columns AS cr ON fkc.referenced_column_id = cr.column_id AND fkc.referenced_object_id = cr.object_id
ORDER BY tp.name, cp.name;
```

---

**建立日期**: 2025-10-12  
**版本**: 1.0  
**適用環境**: SQL Server 本機開發環境

# 資料庫腳本更新說明

## 📅 更新日期
2025年10月13日

---

## ✅ 已更新內容

### 1️⃣ users 表結構更新

#### 新增欄位：

| 欄位名稱 | 資料型別 | 說明 | 約束 |
|---------|---------|------|------|
| student_id | NVARCHAR(255) | 學號 | UNIQUE |
| role | NVARCHAR(255) | 使用者角色 | NOT NULL, DEFAULT 'USER' |
| department | NVARCHAR(255) | 系所/部門 | NULL |
| grade | NVARCHAR(255) | 年級 | NULL |
| avatar | NVARCHAR(255) | 頭像 URL | NULL |

#### 欄位調整：

| 原欄位 | 原型別 | 新型別 | 說明 |
|-------|--------|--------|------|
| username | NVARCHAR(50) | NVARCHAR(255) | 增加長度 |

---

### 2️⃣ 新增索引

```sql
CREATE INDEX IX_users_student_id ON users(student_id);
CREATE INDEX IX_users_role ON users(role);
CREATE INDEX IX_users_department ON users(department);
```

**用途**：
- 加速學號查詢
- 加速角色篩選
- 加速系所查詢

---

### 3️⃣ 測試資料更新

新增第 3 個測試帳號 - **學生帳號**

| 欄位 | 值 |
|-----|---|
| 帳號 | student |
| 密碼 | student123 |
| 郵箱 | student@lhu.edu.tw |
| 學號 | A1234567 |
| 角色 | USER |
| 系所 | 資訊工程系 |
| 年級 | 大三 |
| 性別 | 男 |

---

## 📊 完整的 users 表結構

```sql
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(255) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) UNIQUE,
    student_id NVARCHAR(255) UNIQUE,           -- ✨ 新增
    role NVARCHAR(255) NOT NULL DEFAULT N'USER', -- ✨ 新增
    department NVARCHAR(255),                   -- ✨ 新增
    grade NVARCHAR(255),                        -- ✨ 新增
    gender NVARCHAR(10),
    avatar NVARCHAR(255),                       -- ✨ 新增
    created_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2(6) NOT NULL DEFAULT SYSUTCDATETIME()
);
```

---

## 🔍 與現有資料庫的對應

根據您提供的截圖，新腳本已完全符合現有資料庫結構：

| 資料庫欄位 | 腳本對應 | 狀態 |
|-----------|---------|------|
| id | id | ✅ 一致 |
| created_at | created_at | ✅ 一致 |
| updated_at | updated_at | ✅ 一致 |
| avatar | avatar | ✅ 已加入 |
| department | department | ✅ 已加入 |
| email | email | ✅ 一致 |
| gender | gender | ✅ 一致 |
| grade | grade | ✅ 已加入 |
| password | password | ✅ 一致 |
| role | role | ✅ 已加入 |
| student_id | student_id | ✅ 已加入 |
| username | username | ✅ 一致 |

---

## 🎯 角色系統說明

### 支援的角色類型

| 角色 | 值 | 說明 |
|-----|---|------|
| 管理員 | ADMIN | 系統管理員，擁有所有權限 |
| 一般使用者 | USER | 普通使用者（預設值） |

### 使用範例

```sql
-- 查詢所有管理員
SELECT * FROM users WHERE role = N'ADMIN';

-- 查詢所有學生（有學號的使用者）
SELECT * FROM users WHERE student_id IS NOT NULL;

-- 查詢特定系所的學生
SELECT * FROM users WHERE department = N'資訊工程系';

-- 查詢特定年級的學生
SELECT * FROM users WHERE grade = N'大三';
```

---

## 👥 完整測試帳號列表

| # | 帳號 | 密碼 | 角色 | 學號 | 系所 | 年級 | 說明 |
|---|-----|------|------|------|------|------|------|
| 1 | admin | admin123 | ADMIN | - | 資訊管理處 | - | 管理員 |
| 2 | user | user123 | USER | - | - | - | 一般使用者 |
| 3 | student | student123 | USER | A1234567 | 資訊工程系 | 大三 | 學生 |

---

## 🔄 資料型別說明

### NVARCHAR vs VARCHAR

**為什麼全部使用 NVARCHAR？**

| 型別 | 儲存 | 說明 | 適用場景 |
|-----|------|------|---------|
| VARCHAR | 單字節 | 不支援完整的中文 | 純英文環境 |
| NVARCHAR | 雙字節 | 完整支援中文、日文等 | 多語言環境 |

**本專案使用 NVARCHAR 的原因：**
- ✅ 完整支援繁體中文
- ✅ 避免中文亂碼問題
- ✅ 統一資料型別，減少轉換錯誤
- ✅ 符合現代應用程式需求

---

## 📝 更新的檔案清單

✅ **database-init-complete.sql** - 主 SQL 腳本  
✅ **init-database-complete.bat** - 執行批次檔  
✅ **DATABASE_SCHEMA_DOCUMENTATION.md** - 技術文件  
✅ **DATABASE_INIT_GUIDE.txt** - 使用指南  
✅ **DATABASE_UPDATE_NOTES.md** - 本更新說明（新增）

---

## 🚀 執行方式

更新後的腳本執行方式與之前相同：

### 方式 1: 批次檔（推薦）
```powershell
.\init-database-complete.bat
```

### 方式 2: SSMS
1. 開啟 `database-init-complete.sql`
2. 連線到 `DESKTOP-M21CRKA`
3. 按 F5 執行

### 方式 3: 命令列
```powershell
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -d lhu2 -i database-init-complete.sql
```

---

## ⚠️ 注意事項

1. **此更新會刪除並重建所有資料表**
2. **現有資料會全部遺失**
3. **執行前請確認已備份重要資料**
4. **建議在測試環境先執行**

---

## ✅ 驗證更新

執行腳本後，可使用以下 SQL 驗證：

```sql
-- 1. 檢查 users 表結構
EXEC sp_help 'users';

-- 2. 檢查所有欄位
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    CHARACTER_MAXIMUM_LENGTH,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'users'
ORDER BY ORDINAL_POSITION;

-- 3. 檢查測試帳號
SELECT 
    id,
    username,
    email,
    student_id,
    role,
    department,
    grade,
    gender
FROM users
ORDER BY id;

-- 4. 檢查索引
EXEC sp_helpindex 'users';
```

---

## 🎉 更新完成

現在 SQL 腳本已經完全符合您的資料庫結構需求！

**新增功能：**
- ✅ 學號欄位（student_id）
- ✅ 角色管理（role: ADMIN/USER）
- ✅ 系所資訊（department）
- ✅ 年級資訊（grade）
- ✅ 頭像欄位（avatar）
- ✅ 3 個測試帳號（含學生帳號）
- ✅ 3 個新索引

---

**更新版本**: 2.0  
**更新日期**: 2025-10-13  
**相容性**: SQL Server 2016+  

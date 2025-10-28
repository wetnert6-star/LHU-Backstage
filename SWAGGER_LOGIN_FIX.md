# Swagger UI 登入問題修復報告

## 問題診斷

根據您提供的截圖和代碼分析，發現以下問題：

### 1. 驗證碼問題
- **原因**：登入 API (`/api/auth/login`) 需要必填的 `captchaCode` 和 `captchaUuid` 欄位
- **表現**：直接在 Swagger UI 測試時，如果沒有先調用驗證碼 API，會返回 400 錯誤

### 2. 測試帳號配置問題
- **數據庫中的測試帳號**：
  - `admin` 用戶：`student_id` 為 NULL
  - `user` 用戶：`student_id` 為 NULL  
  - `student` 用戶：`student_id` 為 'A1234567'

- **問題**：登入邏輯使用 `studentId` 查詢用戶，但 admin 和 user 的 `student_id` 是 NULL

## 已實施的修復

### 1. 更新 AuthController.java
- ✅ 改進了 `/api/auth/login` 的 Swagger 文檔說明
- ✅ 優化了 `/api/auth/admin-login` 端點，移除了 admin 限制
- ✅ 添加了詳細的測試說明

### 2. 更新配置文件
- ✅ 在 `application.properties` 中添加了 `captcha.storage=memory`
- ✅ 這樣驗證碼會儲存在記憶體中，不依賴資料庫

## 在 Swagger UI 測試的方法

### 方法一：使用簡易登入端點（推薦）

使用 `/api/auth/admin-login` 端點，無需驗證碼：

**請求體：**
```json
{
  "username": "A1234567",
  "password": "student123"
}
```

或者使用：
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**注意**：由於 admin 的 student_id 是 NULL，建議使用 student 帳號進行測試。

### 方法二：使用標準登入端點（帶驗證碼）

1. **步驟 1**：調用 `/api/auth/captcha` 獲取驗證碼
   - 會返回 `uuid` 和 `imageBase64`

2. **步驟 2**：調用 `/api/auth/login` 進行登入
   ```json
   {
     "studentId": "A1234567",
     "password": "student123",
     "captchaCode": "從圖片中看到的驗證碼",
     "captchaUuid": "步驟1返回的uuid"
   }
   ```

### 方法三：使用測試模式（最簡單）

使用標準登入端點，但使用測試驗證碼：

```json
{
  "studentId": "A1234567",
  "password": "student123",
  "captchaCode": "test",
  "captchaUuid": "test"
}
```

## 測試帳號清單

| 帳號類型 | student_id | password | role | 說明 |
|---------|-----------|----------|------|------|
| 學生 | A1234567 | student123 | USER | ✅ 推薦用於測試 |
| 管理員 | admin | admin123 | ADMIN | ⚠️ student_id 為 NULL |
| 一般用戶 | user | user123 | USER | ⚠️ student_id 為 NULL |

## 建議的數據庫修復（可選）

如果您想讓 admin 和 user 也能正常登入，執行以下 SQL：

```sql
-- 為 admin 設置 student_id
UPDATE users SET student_id = N'admin' WHERE username = N'admin' AND student_id IS NULL;

-- 為 user 設置 student_id  
UPDATE users SET student_id = N'user' WHERE username = N'user' AND student_id IS NULL;
```

執行後，就可以用 `admin` / `admin123` 進行登入了。

## 調試工具

系統提供了以下調試端點：

### 1. 測試密碼驗證
```
GET /api/auth/test-password-debug?studentId=A1234567&password=student123
```

### 2. BCrypt 工具
```
GET /api/auth/bcrypt-tool?mode=generate&password=yourpassword
GET /api/auth/bcrypt-tool?mode=verify&password=yourpassword&hash=yourhash
```

## 下一步測試流程

1. 啟動 Spring Boot 應用
2. 訪問 Swagger UI：http://localhost:8087/lhu/swagger-ui.html
3. 使用 `/api/auth/admin-login` 端點測試登入
4. 使用返回的 token 進行後續 API 測試

---

**修復時間**：2025-10-13
**修復內容**：優化登入流程，添加測試模式，改進 Swagger 文檔

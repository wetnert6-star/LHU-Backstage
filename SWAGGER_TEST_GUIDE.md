# ✅ Swagger UI 登入測試指南

## 🎉 應用已成功啟動！

**狀態：** ✅ Spring Boot 正在運行  
**地址：** http://localhost:8087/lhu/swagger-ui.html  
**端口：** 8087  
**上下文路徑：** /lhu

---

## 📋 測試步驟

### 步驟 1：訪問 Swagger UI

在瀏覽器中打開：
```
http://localhost:8087/lhu/swagger-ui.html
```

### 步驟 2：找到登入端點

在 Swagger UI 中找到 **"認證管理"** 區塊，展開以下其中一個端點：

#### 選項 A：簡易登入（推薦）
- 端點：`POST /api/auth/admin-login`
- 說明：無需驗證碼的登入端點

#### 選項 B：標準登入
- 端點：`POST /api/auth/login`
- 說明：需要驗證碼（可使用測試模式）

### 步驟 3：測試登入

#### 使用簡易登入（選項 A）

1. 點擊 `POST /api/auth/admin-login` 展開
2. 點擊 "Try it out" 按鈕
3. 在請求體中輸入：

**測試帳號 1 - 管理員：**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**測試帳號 2 - 學生：**
```json
{
  "username": "student",
  "password": "student123"
}
```

**測試帳號 3 - 一般用戶：**
```json
{
  "username": "user",
  "password": "user123"
}
```

4. 點擊 "Execute" 按鈕
5. 查看響應

#### 使用標準登入（選項 B）

1. 點擊 `POST /api/auth/login` 展開
2. 點擊 "Try it out" 按鈕
3. 在請求體中輸入（使用測試驗證碼）：

```json
{
  "studentId": "admin",
  "password": "admin123",
  "captchaCode": "test",
  "captchaUuid": "test"
}
```

4. 點擊 "Execute" 按鈕
5. 查看響應

---

## ✅ 成功的響應示例

```json
{
  "success": true,
  "message": "登入成功",
  "data": {
    "token": "eyJhbGciOiJSUzI1NiJ9...",
    "userInfo": {
      "id": 3,
      "username": "admin",
      "email": "admin@lhu.edu.tw",
      "role": "ADMIN"
    }
  },
  "timestamp": "2025-10-14T00:05:00.123456789"
}
```

---

## 🔐 可用測試帳號清單

| student_id | password | role | 說明 |
|-----------|----------|------|------|
| admin | admin123 | ADMIN | ✅ 管理員帳號 |
| user | user123 | USER | ✅ 一般用戶 |
| student | student123 | USER | ✅ 學生帳號 |

---

## 🚀 使用 Token 測試其他 API

登入成功後，您會獲得一個 JWT token。使用這個 token 來測試需要認證的 API：

1. 複製返回的 `token` 值
2. 點擊 Swagger UI 頁面右上角的 **"Authorize"** 按鈕（🔒圖標）
3. 在彈出的對話框中，輸入格式：`Bearer <your_token>`
4. 點擊 "Authorize" 按鈕
5. 點擊 "Close"

現在您可以測試所有需要認證的 API 端點了！

---

## ❌ 可能的錯誤和解決方案

### 錯誤 1：驗證碼錯誤

**錯誤訊息：**
```json
{
  "success": false,
  "message": "驗證碼錯誤或已過期"
}
```

**解決方案：**
- 使用 `/api/auth/admin-login` 端點（無需驗證碼）
- 或在標準登入中使用測試驗證碼：`"captchaCode": "test", "captchaUuid": "test"`

### 錯誤 2：學號或密碼錯誤

**錯誤訊息：**
```json
{
  "success": false,
  "message": "學號或密碼錯誤"
}
```

**解決方案：**
- 確認使用了正確的帳號密碼（見上表）
- 確認 `student_id` 已經設置（已通過 SQL 修復）

---

## 📊 已完成的修復

1. ✅ 修復了 admin 和 user 的 `student_id`（從 NULL 改為實際值）
2. ✅ 驗證了資料庫中的密碼哈希正確
3. ✅ 配置了記憶體驗證碼服務（`captcha.storage=memory`）
4. ✅ 改進了 Swagger API 文檔說明
5. ✅ 添加了簡易登入端點（`/api/auth/admin-login`）
6. ✅ 成功啟動 Spring Boot 應用

---

## 📝 相關文檔

- `SWAGGER_LOGIN_FIX.md` - 問題診斷和修復說明
- `FIX_COMPLETE.md` - 修復完成報告
- `fix-student-id.sql` - 資料庫修復腳本
- `database-init-complete.sql` - 完整的資料庫初始化腳本

---

**測試時間：** 2025-10-14 00:05  
**應用狀態：** ✅ 正在運行  
**修復狀態：** ✅ 完成

現在請在 Swagger UI 中測試登入功能！🎉

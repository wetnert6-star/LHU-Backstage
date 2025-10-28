# 🚨 Swagger UI JSON 格式錯誤修復

## 問題描述

**錯誤訊息：**
```
JSON parse error: Unrecognized token 'admin': was expecting (JSON String, Number, Array, Object or token 'null', 'true' or 'false')
```

這個錯誤表示請求體的 JSON 格式不正確。

## 原因

在 Swagger UI 的 "Request body" 區域中，需要輸入**完整且正確格式的 JSON**，而不是簡單的鍵值對。

## ✅ 正確的做法

### 在 Swagger UI 中測試 `/api/auth/login`

1. 展開 `POST /api/auth/login` 端點
2. 點擊 "Try it out" 按鈕
3. 在 "Request body" 文本框中，**輸入完整的 JSON**（包含引號和逗號）：

```json
{
  "studentId": "admin",
  "password": "admin123",
  "captchaCode": "test",
  "captchaUuid": "test"
}
```

**重要：**
- ✅ 所有的鍵（key）必須用雙引號包圍：`"studentId"`
- ✅ 所有的字串值也必須用雙引號包圍：`"admin"`
- ✅ 每個鍵值對之間用逗號分隔
- ✅ 整個對象用大括號 `{}` 包圍

### ❌ 錯誤的格式

```
studentId: admin
password: admin123
```

或

```
{
  studentId: admin,
  password: admin123
}
```

這些格式都是**錯誤的**，因為缺少引號。

## 🎯 推薦：使用簡易登入端點

如果覺得 JSON 格式麻煩，建議使用 **`/api/auth/admin-login`** 端點：

1. 展開 `POST /api/auth/admin-login` 端點
2. 點擊 "Try it out" 按鈕
3. 輸入：

```json
{
  "username": "admin",
  "password": "admin123"
}
```

這個端點只需要兩個欄位，更簡單！

## 📋 完整的測試步驟（含截圖說明）

### 步驟 1：找到登入端點
在 Swagger UI 頁面向下滾動，找到 **"認證管理"** (Auth Controller) 區塊。

### 步驟 2：展開端點
點擊 `POST /api/auth/admin-login` 或 `POST /api/auth/login`。

### 步驟 3：啟用測試模式
點擊右側的 **"Try it out"** 按鈕。

### 步驟 4：輸入 JSON
在 "Request body" 文本框中：

**方案 A - 簡易登入（推薦）：**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**方案 B - 標準登入：**
```json
{
  "studentId": "admin",
  "password": "admin123",
  "captchaCode": "test",
  "captchaUuid": "test"
}
```

### 步驟 5：執行請求
點擊藍色的 **"Execute"** 按鈕。

### 步驟 6：查看結果
向下滾動查看 "Server response" 區域，應該看到：

**成功響應：**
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
  "timestamp": "2025-10-14T00:10:00.123456789"
}
```

## 🔄 如果還是遇到問題

### 方法 1：複製貼上
直接複製下面的 JSON（確保複製了所有引號）：

```json
{"username":"admin","password":"admin123"}
```

### 方法 2：使用 curl 命令
在終端中執行：

```bash
curl -X POST "http://localhost:8087/lhu/api/auth/admin-login" -H "accept: */*" -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

### 方法 3：使用 PowerShell
```powershell
$body = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8087/lhu/api/auth/admin-login" -Method Post -Body $body -ContentType "application/json"
```

## 📝 已更新的內容

我已經為 `LoginRequest` 添加了 Swagger 註解，現在需要：

1. **重新啟動應用**以套用更改
2. 刷新 Swagger UI 頁面
3. 再次嘗試登入

重新啟動後，Swagger UI 會顯示更好的範例和說明！

---

**更新時間：** 2025-10-14 00:10  
**狀態：** ✅ 代碼已更新，等待重啟應用

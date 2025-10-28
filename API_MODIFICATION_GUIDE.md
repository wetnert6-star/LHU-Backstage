# LHU Backend API 修改說明文件

## 📋 API 修改摘要

我們將登入機制從使用 `username` 改為使用 `studentId`（學號），以下是需要前端配合修改的 API 端點。

---

## 🔐 1. 登入 API

### 端點
```
POST /api/auth/login
```

### ❌ 修改前 (舊版)
```json
{
  "username": "ADMIN001",
  "password": "admin123",
  "captchaCode": "1234",
  "captchaUuid": "uuid-string"
}
```

### ✅ 修改後 (新版)
```json
{
  "studentId": "ADMIN001",
  "password": "admin123", 
  "captchaCode": "1234",
  "captchaUuid": "uuid-string"
}
```

### 🔄 欄位變更
- `username` → `studentId` (必須修改)
- `password` 保持不變
- `captchaCode` 保持不變
- `captchaUuid` 保持不變

### 📝 驗證訊息更新
- 錯誤訊息：`"學號不能為空"` (原本是 "使用者名稱不能為空")

---

## 🔒 2. 忘記密碼 API

### 端點
```
POST /api/auth/forgotPassword
```

### ❌ 修改前 (舊版)
```json
{
  "username": "ADMIN001",
  "email": "admin@example.com"
}
```

### ✅ 修改後 (新版)
```json
{
  "studentId": "ADMIN001",
  "email": "admin@example.com"
}
```

### 🔄 欄位變更
- `username` → `studentId` (必須修改)
- `email` 保持不變

---

## 📊 3. 回應資料說明

### 登入成功回應 (無變更)
```json
{
  "success": true,
  "message": "登入成功",
  "data": {
    "token": "jwt-token-string",
    "expiresIn": 3600000,
    "userInfo": {
      "id": 1,
      "username": "李小明",  // 顯示名稱 (真實姓名)
      "email": "admin@example.com",
      "role": "ADMIN"
    }
  },
  "timestamp": "2025-09-04T..."
}
```

### ⚠️ 重要說明
- 回應中的 `userInfo.username` 現在是 **顯示名稱**（真實姓名）
- 登入時使用的是 `studentId`（學號）
- JWT Token 中包含的是學號信息

---

## 🎯 4. 測試用帳號

### 管理員帳號
```json
{
  "studentId": "ADMIN001",
  "password": "admin123"
}
```

### 學生帳號範例
```json
{
  "studentId": "D12345001",
  "password": "學生密碼"
}
```

---

## 🔧 5. 前端需要修改的地方

### 5.1 登入表單
```javascript
// ❌ 舊版
const loginData = {
  username: usernameValue,    // 改為 studentId
  password: passwordValue,
  captchaCode: captchaValue,
  captchaUuid: captchaUuidValue
};

// ✅ 新版
const loginData = {
  studentId: studentIdValue,  // 欄位名稱改變
  password: passwordValue,
  captchaCode: captchaValue,
  captchaUuid: captchaUuidValue
};
```

### 5.2 忘記密碼表單
```javascript
// ❌ 舊版
const forgotData = {
  username: usernameValue,    // 改為 studentId
  email: emailValue
};

// ✅ 新版
const forgotData = {
  studentId: studentIdValue,  // 欄位名稱改變
  email: emailValue
};
```

### 5.3 表單驗證訊息
```javascript
// 更新驗證錯誤訊息
const validationMessages = {
  studentId: {
    required: "學號不能為空",      // 原本是 "使用者名稱不能為空"
    invalid: "請輸入有效的學號"
  }
};
```

### 5.4 HTML 表單標籤
```html
<!-- ❌ 舊版 -->
<label>使用者名稱：</label>
<input name="username" placeholder="請輸入使用者名稱" />

<!-- ✅ 新版 -->
<label>學號：</label>
<input name="studentId" placeholder="請輸入學號" />
```

---

## 🧪 6. API 測試

### 使用 curl 測試
```bash
# 登入測試
curl -X POST "http://20.78.19.10:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "ADMIN001",
    "password": "admin123",
    "captchaCode": "test",
    "captchaUuid": "test"
  }'

# 忘記密碼測試
curl -X POST "http://20.78.19.10:8080/api/auth/forgotPassword" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "ADMIN001",
    "email": "admin@example.com"
  }'
```

### 預期成功回應
- HTTP 狀態碼：200
- 回應包含 `"success": true`
- 登入成功會返回 JWT token

### 預期錯誤回應
- HTTP 狀態碼：400
- 錯誤訊息：`"學號或密碼錯誤"`、`"學號不能為空"` 等

---

## 📱 7. 前端檢查清單

- [ ] 登入表單：`username` 欄位改為 `studentId`
- [ ] 忘記密碼表單：`username` 欄位改為 `studentId`
- [ ] 表單驗證：更新欄位名稱和錯誤訊息
- [ ] API 請求：確保發送正確的欄位名稱
- [ ] 使用者介面：標籤文字改為 "學號"
- [ ] 測試：使用 ADMIN001/admin123 測試登入功能

---

## 🚨 常見問題

### Q: 為什麼會出現 "輸入驗證失敗" 錯誤？
A: 通常是因為前端還在發送 `username` 欄位，但後端現在要求 `studentId` 欄位。

### Q: 舊的使用者資料會受影響嗎？
A: 不會。我們保留了所有使用者資料，只是改變了登入時使用的欄位識別方式。

### Q: 顯示的使用者名稱會變嗎？
A: 不會。登入後顯示的還是原本的真實姓名，只是登入時改用學號。

---

## 📞 聯絡資訊

如有任何技術問題，請參考此文件或聯絡後端開發團隊。

**修改完成日期**: 2025年9月4日
**API 版本**: StudentID Login Update
**相容性**: 需要前端配合修改

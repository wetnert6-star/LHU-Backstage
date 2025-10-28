# Swagger UI 登入問題修復完成報告

## 問題總結

### 根本原因
1. **student_id 為 NULL** - admin 和 user 的 student_id 欄位為 NULL，導致登入查詢失敗
2. **密碼哈希正確** - 資料庫中的密碼哈希是正確的，問題不在密碼

### 錯誤訊息
```
"success": false,
"message": "學號或密碼錯誤"
```

實際上是因為 `userRepository.findByStudentId(request.getStudentId())` 找不到用戶。

## 已執行的修復

### 1. 更新資料庫
執行了 `fix-student-id.sql`，為 admin 和 user 設置了 student_id：
- admin: student_id設置為 'admin'
- user: student_id設置為 'user'  
- student: student_id保持為 'student'

### 2. 更新代碼
- ✅ 修改了 `AuthController.java`，改進 Swagger 文檔
- ✅ 添加了 `/api/auth/admin-login` 端點的詳細說明
- ✅ 配置了 `captcha.storage=memory` 使用記憶體驗證碼

### 3. 更新 SQL 腳本
- ✅ 更新了 `database-init-complete.sql` 使用正確的密碼哈希和 student_id

## 現在可用的測試帳號

| student_id | password | role | email | 說明 |
|-----------|----------|------|-------|------|
| admin | admin123 | ADMIN | admin@lhu.edu.tw | ✅ 管理員 |
| user | user123 | USER | user@lhu.edu.tw | ✅ 一般用戶 |
| student | student123 | USER | student@lhu.edu.tw | ✅ 學生 |

## 在 Swagger UI 中測試

### 方法 1：使用簡易登入（推薦）

端點：`POST /api/auth/admin-login`

請求體：
```json
{
  "username": "admin",
  "password": "admin123"
}
```

或：
```json
{
  "username": "student",
  "password": "student123"
}
```

### 方法 2：使用標準登入（帶測試驗證碼）

端點：`POST /api/auth/login`

請求體：
```json
{
  "studentId": "admin",
  "password": "admin123",
  "captchaCode": "test",
  "captchaUuid": "test"
}
```

## 下一步

1. **停止佔用 8087 端口的進程**
   ```powershell
   # 查找進程
   netstat -ano | findstr :8087
   
   # 停止進程（替換 <PID> 為實際的進程 ID）
   taskkill /F /PID <PID>
   
   # 或直接停止所有 Java 進程
   Get-Process -Name java | Stop-Process -Force
   ```

2. **重新啟動 Spring Boot**
   ```powershell
   cd "d:\lhu-backend - 複製"
   .\gradlew.bat bootRun
   ```

3. **訪問 Swagger UI**
   ```
   http://localhost:8087/lhu/swagger-ui.html
   ```

4. **測試登入**
   - 使用 `/api/auth/admin-login` 端點
   - 輸入 `{"username": "admin", "password": "admin123"}`
   - 應該會返回 token 和用戶資訊

## 資料庫修復腳本

已創建以下腳本供未來使用：
- `fix-student-id.sql` - 修復 student_id（已執行）
- `database-init-complete.sql` - 完整的資料庫初始化腳本（已更新）

---

**修復時間**：2025-10-13 23:48
**狀態**：✅ 資料庫已修復，等待重啟應用測試

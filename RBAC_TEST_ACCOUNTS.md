# 校園APP RBAC測試帳號說明

## ✅ 已建立的測試帳號

所有測試帳號已透過 `DataInitializer.java` 自動建立在資料庫中。

### 📋 測試帳號清單

| 角色層級 | 角色名稱 | 帳號 | 密碼 | Email | 部門 | 權限範圍 |
|---------|---------|------|------|-------|------|---------|
| 🏛️ R1 | 系統管理員 | `admin` | `admin123` | admin@lhu.edu.tw | 資訊管理處 | 全系統最高權限 |
| 🧑‍💼 R2 | 校級管理員 | `campus` | `campus123` | campus@lhu.edu.tw | 教務處 | 全校級別管理 |
| 🏢 R3 | 單位管理員 | `dept` | `dept123` | dept@lhu.edu.tw | 資訊工程系 | 單位內管理 |
| 👨‍🏫 R4 | 教師職員 | `teacher` | `teacher123` | teacher@lhu.edu.tw | 資訊工程系 | 教學相關功能 |
| 🎒 R5 | 學生 | `student` | `student123` | student@lhu.edu.tw | 資訊工程系 | 學生基本功能 |
| 🔧 測試 | 測試管理員 | `123` | `123` | 123@test.com | 測試部門 | 系統管理員 |

## 🔄 資料建立方式

### 方式一: 自動建立 (推薦)
每次啟動 Spring Boot 時,`DataInitializer.java` 會自動檢查並建立/更新這些測試帳號。

```bash
# 重啟 Spring Boot 即可
.\gradlew.bat bootRun
```

### 方式二: SQL 腳本
執行 `database/init/create-rbac-users.sql` 手動建立。

```bash
cd database\init
sqlcmd -S localhost -d lhu_backend -U sa -P your_password -i create-rbac-users.sql
```

## 🌐 登入測試

### 管理後台登入
訪問: http://localhost:8087/lhu/admin-dashboard.html

使用任一測試帳號登入即可。

### API 登入測試
```powershell
# 測試登入
$body = '{"username":"admin","password":"admin123"}'
$response = Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/auth/admin-login' `
    -Method POST -Body $body -ContentType 'application/json' -UseBasicParsing

# 獲取 token
$token = ($response.Content | ConvertFrom-Json).data.token

# 查詢使用者列表 (需要 R1-R3 權限)
$headers = @{Authorization="Bearer $token"}
Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/users' `
    -Headers $headers -UseBasicParsing
```

## 📊 統計資料

透過 `/api/users/statistics` 端點可查看各角色使用者數量:

```json
{
  "success": true,
  "message": "統計資料獲取成功",
  "data": {
    "totalUsers": 7,
    "systemAdminUsers": 2,
    "campusAdminUsers": 1,
    "deptAdminUsers": 1,
    "teacherStaffUsers": 1,
    "studentUsers": 1
  }
}
```

## 🔐 權限說明

### API 端點權限對照表

| 端點路徑 | R1 | R2 | R3 | R4 | R5 |
|---------|----|----|----|----|-----|
| `/api/users` (列表) | ✅ | ✅ | ✅ | ❌ | ❌ |
| `/api/users/{id}` (查詢) | ✅ | ✅ | ✅ | ❌ | ❌ |
| `/api/users/{id}` (更新) | ✅ | ✅ | ✅ | ❌ | ❌ |
| `/api/users/{id}` (刪除) | ✅ | ✅ | ❌ | ❌ | ❌ |
| `/api/users/statistics` | ✅ | ✅ | ✅ | ❌ | ❌ |
| `/api/repairs/**` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `/api/posts/**` | ✅ | ✅ | ✅ | ✅ | ✅ |

## 🛠️ 修改測試帳號

編輯 `src/main/java/com/example/lhubackend/config/DataInitializer.java`:

```java
private void createDefaultUsers() {
    // 修改這裡的帳號資訊
    createOrUpdateUser("admin", "系統管理員", "admin@lhu.edu.tw", "admin123", 
        "資訊管理處", User.Gender.男, User.Role.SYSTEM_ADMIN, null);
    
    // ... 其他帳號
}
```

修改後重新編譯並啟動:
```bash
.\gradlew.bat build -x test
.\gradlew.bat bootRun
```

## 📝 注意事項

1. **密碼加密**: 所有密碼都使用 BCrypt 加密儲存
2. **自動更新**: DataInitializer 會在每次啟動時更新現有帳號的密碼和角色
3. **測試用途**: 這些帳號僅供開發測試使用,正式環境請刪除或修改密碼
4. **向下相容**: 舊的 `ADMIN` 和 `USER` 角色仍然保留,但已標記為 `@Deprecated`

## 🎯 下一步

- [x] 建立 R1-R5 測試帳號 ✅
- [x] 測試所有角色登入 ✅
- [x] 驗證權限控制 ✅
- [ ] 測試前端管理介面
- [ ] 測試資料過濾功能
- [ ] 部署到測試環境

---

**建立日期**: 2025-10-27  
**最後更新**: 2025-10-27  
**狀態**: ✅ 完成並測試通過

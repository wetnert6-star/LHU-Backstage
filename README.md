# LHU Backend - 本機開發版

這是一個基於 Spring Boot 3.3.5 的後端應用程式，使用 JDK 17 和 Gradle 建置工具。

> 🏠 **此版本專為本機開發環境優化配置**

## 📋 技術棧

- **Spring Boot**: 3.3.5
- **Java**: 17
- **建置工具**: Gradle 8.10.2
- **資料庫**: MS SQL Server (本機)
- **認證**: Spring Security + JWT
- **API 文件**: Swagger/OpenAPI 3
- **依賴項目**:
  - Spring Web
  - Spring Data JPA
  - Spring Boot Actuator
  - Spring Boot Validation
  - Spring Security
  - JJWT (JSON Web Token)
  - MS SQL Server JDBC Driver
  - H2 Database (測試用)
  - Lombok
  - BCrypt (密碼加密)
  - SpringDoc OpenAPI

---

## 🗄️ 本機資料庫配置

### SQL Server 設定
- **伺服器名稱**: DESKTOP-M21CRKA
- **埠號**: 1433
- **資料庫名稱**: lhu2
- **認證方式**: SQL Server 驗證
- **帳號**: sa
- **密碼**: g23882332

### 環境切換
- **預設**: 使用本機 SQL Server (`lhu2`)
- **測試用**: 使用 H2 記憶體資料庫 (`--spring.profiles.active=local`)

---

## 🚀 快速開始

### ✅ 前置需求

- ✅ JDK 17 或更高版本
- ✅ SQL Server (已安裝並執行)
- ✅ 資料庫 `lhu2` 已建立

### 📦 首次設定

#### 1️⃣ 初始化資料庫

```powershell
# 執行資料庫初始化腳本
.\init-database.bat
```

或手動執行 SQL：

```sql
CREATE DATABASE lhu2;
GO

USE lhu2;
GO
```

#### 2️⃣ 啟動應用程式

**方法 A - 使用快速啟動腳本（推薦）**

```powershell
# 使用批次檔
.\start-local.bat

# 或使用 PowerShell 腳本（有彩色輸出）
.\start-local.ps1
```

**方法 B - 使用 Gradle 指令**

```powershell
# Windows PowerShell
.\gradlew.bat bootRun

# 或使用特定 profile
.\gradlew.bat bootRun --args="--spring.profiles.active=local-sqlserver"
```

#### 3️⃣ 驗證啟動成功

開啟瀏覽器訪問：

- 🌐 **Swagger UI**: http://localhost:8087/lhu/swagger-ui.html
- 💚 **健康檢查**: http://localhost:8087/lhu/actuator/health
- 📖 **API 文件**: http://localhost:8087/lhu/v3/api-docs

---

## 🔧 常用指令

### 建置專案

```powershell
# 清理舊的建置檔案
.\gradlew.bat clean

# 建置專案
.\gradlew.bat build

# 清理並建置
.\gradlew.bat clean build
```

### 執行測試

```powershell
# 執行所有測試
.\gradlew.bat test

# 執行特定測試
.\gradlew.bat test --tests "com.example.lhubackend.*"
```

### 停止應用程式

在執行視窗按 `Ctrl + C` 即可停止

---

## 📚 API 文件

啟動後請訪問 **Swagger UI** 查看完整的 API 文件：

🌐 http://localhost:8087/lhu/swagger-ui.html

### 主要 API 端點

#### 🔐 認證 API
- `POST /lhu/auth/login` - 使用者登入
- `POST /lhu/auth/logout` - 使用者登出
- `GET /lhu/auth/validate` - 驗證 Token

#### 👤 使用者 API
- `GET /lhu/api/users` - 取得所有使用者
- `GET /lhu/api/users/{id}` - 取得特定使用者
- `POST /lhu/api/users` - 建立新使用者
- `PUT /lhu/api/users/{id}` - 更新使用者
- `DELETE /lhu/api/users/{id}` - 刪除使用者

#### 🗄️ 資料庫測試 API
- `GET /lhu/api/database/test` - 測試資料庫連線
- `GET /lhu/api/database/info` - 取得資料庫資訊

> 💡 完整的 API 說明請參考 `API_DOC.md` 和 `API_ENDPOINTS.md`

---

## 🔐 認證與授權

### JWT Token 機制
- Token 有效期：**24 小時** (86400 秒)
- 每次請求需在 Header 中帶入：`Authorization: Bearer <token>`

### 預設測試帳號

**管理員帳號：**
- 帳號：`admin`
- 密碼：`admin123`
- 角色：`ADMIN`

**一般使用者：**
- 帳號：`user`
- 密碼：`user123`
- 角色：`USER`

### 密碼安全性
- 使用 **BCrypt** 加密儲存
- 登入時驗證明文密碼與資料庫雜湊值

---

## 🗄️ 資料庫說明

### 自動建立表格
Hibernate 會在應用程式啟動時自動建立所需的資料表結構（`ddl-auto=update`）

### 資料表架構
詳細的資料表架構請參考：
- `src/main/resources/schema.sql` - 完整的 Schema 定義
- Entity 類別位於：`src/main/java/com/example/lhubackend/entity/`

### 資料庫管理

**備份資料庫：**
```powershell
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -Q "BACKUP DATABASE lhu2 TO DISK='D:\Backup\lhu2_backup.bak'"
```

**還原資料庫：**
```powershell
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -Q "RESTORE DATABASE lhu2 FROM DISK='D:\Backup\lhu2_backup.bak' WITH REPLACE"
```

---

## 📊 監控與健康檢查

### Actuator 端點
- 💚 http://localhost:8087/lhu/actuator/health
- 📊 http://localhost:8087/lhu/actuator/metrics
- ℹ️ http://localhost:8087/lhu/actuator/info

---

## 📁 專案結構

```
lhu-backend/
├── src/
│   ├── main/
│   │   ├── java/com/example/lhubackend/
│   │   │   ├── LhuBackendApplication.java       # 主程式入口
│   │   │   ├── config/                          # 配置類別
│   │   │   ├── controller/                      # REST API 控制器
│   │   │   ├── service/                         # 業務邏輯服務
│   │   │   ├── repository/                      # 資料庫存取層
│   │   │   ├── entity/                          # 資料模型
│   │   │   ├── dto/                             # 資料傳輸物件
│   │   │   └── security/                        # 安全性配置
│   │   └── resources/
│   │       ├── application.properties           # 主配置檔（本機）
│   │       ├── application-local-sqlserver.properties  # 本機 SQL Server
│   │       ├── application-local.properties     # H2 測試配置
│   │       └── schema.sql                       # 資料庫結構
│   └── test/                                    # 測試程式碼
├── gradle/                                      # Gradle Wrapper
├── build.gradle                                 # Gradle 建置配置
├── settings.gradle                              # Gradle 設定
├── start-local.bat                              # Windows 快速啟動
├── start-local.ps1                              # PowerShell 啟動腳本
├── init-database.bat                            # 資料庫初始化
├── LOCAL_SETUP_GUIDE.md                         # 詳細設定指南
└── README.md                                    # 本檔案
```

---

## 🐛 常見問題排解

詳細的問題排解請參考 `LOCAL_SETUP_GUIDE.md`

### 無法連線到資料庫
1. 確認 SQL Server 服務已啟動
2. 確認資料庫 `lhu2` 已建立
3. 檢查帳號密碼是否正確

### 埠號被佔用
```powershell
# 查看佔用 8087 埠的程序
Get-NetTCPConnection -LocalPort 8087

# 終止程序（小心確認）
Stop-Process -Id <程序ID>
```

### 中文顯示亂碼
確認資料庫定序設定為支援中文（繁體中文）

---

## 📖 相關文件

- 📘 [本機設定指南](LOCAL_SETUP_GUIDE.md) - 詳細的設定步驟
- 📗 [API 文件](API_DOC.md) - API 使用說明
- 📕 [API 端點列表](API_ENDPOINTS.md) - 所有端點清單
- 📙 [API 修改指南](API_MODIFICATION_GUIDE.md) - 如何修改 API

---

## 🎯 開發工作流程

1. **啟動開發環境** - 執行 `.\start-local.bat`
2. **查看 API 文件** - 訪問 Swagger UI
3. **開發新功能** - 修改程式碼
4. **測試功能** - 使用 Swagger UI 或 Postman 測試
5. **執行單元測試** - `.\gradlew.bat test`
6. **提交變更** - Git commit & push

---

## 📝 授權

此專案僅供學習與開發使用。

---

**開發愉快！** 🚀

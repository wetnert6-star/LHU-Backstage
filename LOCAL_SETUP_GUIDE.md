# 本機開發環境設定指南

## 📋 環境需求

### 必要軟體
- ✅ JDK 17 或更高版本
- ✅ SQL Server (已安裝並執行中)
- ✅ Gradle (專案已包含 Gradle Wrapper，無需額外安裝)

### 資料庫資訊
- **伺服器名稱**: DESKTOP-M21CRKA
- **埠號**: 1433
- **資料庫名稱**: lhu2
- **認證方式**: SQL Server 驗證
- **帳號**: sa
- **密碼**: g23882332

---

## 🚀 快速啟動步驟

### 步驟 1: 確認 SQL Server 執行中

開啟 PowerShell 並執行：

```powershell
# 檢查 SQL Server 服務狀態
Get-Service -Name "MSSQL*" | Select-Object Name, Status, DisplayName
```

如果服務未執行，請啟動它：

```powershell
# 啟動 SQL Server 服務 (需要管理員權限)
Start-Service -Name "MSSQLSERVER"
```

### 步驟 2: 建立資料庫 (如果尚未建立)

使用 SQL Server Management Studio (SSMS) 或執行以下 SQL 指令：

```sql
-- 建立資料庫
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'lhu2')
BEGIN
    CREATE DATABASE lhu2;
END
GO

-- 設定資料庫定序支援中文
ALTER DATABASE lhu2 
COLLATE Chinese_Taiwan_Stroke_CI_AS;
GO
```

### 步驟 3: 測試資料庫連線

在專案根目錄執行：

```powershell
# 測試資料庫連線 (使用 sqlcmd)
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -d lhu2 -Q "SELECT @@VERSION"
```

### 步驟 4: 啟動應用程式

在專案根目錄 (`d:\lhu-backend - 複製`) 執行：

```powershell
# 使用本機 SQL Server 配置啟動
.\gradlew.bat bootRun --args='--spring.profiles.active=local-sqlserver'
```

或者使用簡化命令：

```powershell
# 直接執行 (如果已設定預設 profile)
.\gradlew.bat bootRun
```

### 步驟 5: 驗證啟動成功

應用程式啟動後，開啟瀏覽器訪問：

- **API 文件 (Swagger UI)**: http://localhost:8087/lhu/swagger-ui.html
- **健康檢查**: http://localhost:8087/lhu/actuator/health
- **API 文件 JSON**: http://localhost:8087/lhu/v3/api-docs

---

## 🔧 常用指令

### 清理並重新建置

```powershell
# 清理舊的建置檔案
.\gradlew.bat clean

# 重新建置專案
.\gradlew.bat build

# 清理 + 建置 + 啟動
.\gradlew.bat clean build bootRun --args='--spring.profiles.active=local-sqlserver'
```

### 執行測試

```powershell
# 執行所有測試
.\gradlew.bat test

# 執行特定測試
.\gradlew.bat test --tests "com.example.lhubackend.*"
```

### 檢視日誌

應用程式日誌會直接輸出到控制台。如需儲存日誌：

```powershell
# 啟動並將日誌輸出到檔案
.\gradlew.bat bootRun --args='--spring.profiles.active=local-sqlserver' 2>&1 | Tee-Object -FilePath "app.log"
```

---

## 📁 檔案上傳路徑

檔案會上傳到專案根目錄下的 `uploads/` 資料夾：

```
d:\lhu-backend - 複製\uploads\
```

此資料夾會在首次上傳檔案時自動建立。

---

## 🐛 常見問題排解

### 問題 1: 無法連線到資料庫

**錯誤訊息**: `Cannot open database "lhu2" requested by the login`

**解決方法**:
1. 確認資料庫 `lhu2` 已建立
2. 確認 sa 帳號有權限存取該資料庫
3. 檢查 SQL Server 是否允許 SQL Server 驗證

```sql
-- 授予 sa 權限
USE lhu2;
GO
EXEC sp_addrolemember 'db_owner', 'sa';
GO
```

### 問題 2: 埠號 8087 已被佔用

**錯誤訊息**: `Port 8087 was already in use`

**解決方法**:
```powershell
# 查看佔用 8087 埠的程序
Get-NetTCPConnection -LocalPort 8087 | Select-Object OwningProcess

# 終止該程序 (請小心確認)
Stop-Process -Id <程序ID> -Force
```

或修改埠號：
```properties
# 在 application-local-sqlserver.properties 中修改
server.port=8088
```

### 問題 3: Gradle 建置失敗

**解決方法**:
```powershell
# 清理 Gradle 快取
.\gradlew.bat clean --refresh-dependencies

# 重新下載相依套件
.\gradlew.bat build --refresh-dependencies
```

### 問題 4: 中文字顯示亂碼

**確認事項**:
1. 資料庫定序是否設定為支援中文
2. 連線字串是否包含 `characterEncoding=UTF-8;useUnicode=true`
3. 檢查 PowerShell 編碼：

```powershell
# 設定 PowerShell 為 UTF-8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$env:JAVA_TOOL_OPTIONS = "-Dfile.encoding=UTF-8"
```

---

## 🔄 切換到其他環境

### 切換到 Azure 生產環境

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=azure'
```

### 切換到 Docker 環境

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=docker'
```

### 切換到 H2 記憶體資料庫 (測試用)

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

---

## 📊 資料庫管理

### 備份資料庫

```powershell
# 使用 sqlcmd 備份
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -Q "BACKUP DATABASE lhu2 TO DISK='D:\Backup\lhu2_backup.bak'"
```

### 還原資料庫

```powershell
# 還原資料庫
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -Q "RESTORE DATABASE lhu2 FROM DISK='D:\Backup\lhu2_backup.bak' WITH REPLACE"
```

### 重設資料庫 (清空所有資料表)

```sql
USE lhu2;
GO

-- 停用所有外鍵約束
EXEC sp_MSforeachtable 'ALTER TABLE ? NOCHECK CONSTRAINT ALL';

-- 刪除所有資料表資料
EXEC sp_MSforeachtable 'DELETE FROM ?';

-- 啟用所有外鍵約束
EXEC sp_MSforeachtable 'ALTER TABLE ? WITH CHECK CHECK CONSTRAINT ALL';
GO
```

---

## 🎯 開發工作流程建議

1. **開發階段**: 使用 `local-sqlserver` profile 在本機測試
2. **測試階段**: 確保所有功能正常運作
3. **整合測試**: 使用 `local` profile (H2) 執行單元測試
4. **部署前**: 切換到 `azure` 或目標環境 profile 進行最終測試
5. **部署**: 使用 CI/CD 或手動部署到生產環境

---

## 📞 技術支援

如遇到問題，請檢查：
1. 日誌檔案中的錯誤訊息
2. SQL Server 錯誤日誌
3. 網路連線狀態
4. 防火牆設定

---

## 📝 下一步

完成本機設定後，您可以：
- ✅ 開始開發新功能
- ✅ 執行完整的整合測試
- ✅ 準備部署到其他環境（Azure, AWS, etc.）
- ✅ 設定 CI/CD 流程

**祝開發順利！** 🚀

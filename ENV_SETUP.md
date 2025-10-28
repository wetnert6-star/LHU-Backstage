# LHU Backend - 環境變數設定指南

## 設定方式

此專案使用 `.env` 檔案來管理敏感的環境變數（如 Azure OAuth2 金鑰）。

### 1. 本地開發環境設定

1. 複製 `.env.example` 為 `.env`：
   ```powershell
   Copy-Item .env.example .env
   ```

2. 編輯 `.env` 檔案，填入實際的金鑰值：
   ```env
   AZURE_CLIENT_SECRET=your_actual_secret_here
   ```

3. **重要**：`.env` 檔案已加入 `.gitignore`，不會被提交到版本控制。

### 2. Spring Boot 讀取環境變數

Spring Boot 會自動讀取系統環境變數。在 `application-azure.properties` 中使用：
```properties
spring.security.oauth2.client.registration.azure.client-secret=${AZURE_CLIENT_SECRET}
```

### 3. 執行應用程式

#### 方式一：使用 Gradle（推薦本地開發）
```powershell
# Windows PowerShell - 設定環境變數並執行
$env:AZURE_CLIENT_SECRET="your_actual_azure_secret_here"
.\gradlew.bat bootRun
```

#### 方式二：使用 VS Code Task
如果使用 VS Code 的 Spring Boot Run task，需要設定環境變數：

在 `.vscode/tasks.json` 中加入：
```json
{
  "label": "Spring Boot Run",
  "type": "shell",
  "command": ".\\gradlew.bat",
  "args": ["bootRun"],
  "options": {
    "env": {
      "AZURE_CLIENT_SECRET": "${env:AZURE_CLIENT_SECRET}"
    }
  }
}
```

### 4. Azure 部署環境設定

在 Azure App Service 中設定環境變數：

1. 進入 Azure Portal → 你的 App Service
2. 左側選單：Settings → Configuration
3. Application settings → New application setting
4. 加入：
   - Name: `AZURE_CLIENT_SECRET`
   - Value: `your_actual_azure_secret_here`
5. 儲存並重啟服務

### 5. 其他環境變數（未來擴充）

可在 `.env` 加入其他敏感資訊：
```env
# Database
DB_PASSWORD=your_db_password

# JWT
JWT_SECRET=your_jwt_secret

# Mail
MAIL_PASSWORD=your_mail_password
```

對應修改 `application-azure.properties`：
```properties
datasource.lhu.password=${DB_PASSWORD:YOUR_DB_PASSWORD}
jwt.secret=${JWT_SECRET:lhuplatform}
spring.mail.password=${MAIL_PASSWORD:FET@pu10600}
```

## 安全注意事項

1. ✅ **永遠不要**將 `.env` 檔案提交到 Git
2. ✅ `.env.example` 可以提交，但只包含範例值
3. ✅ 使用強密碼和定期輪換金鑰
4. ✅ 在 CI/CD pipeline 中使用安全的 secrets 管理工具
5. ✅ 生產環境建議使用 Azure Key Vault 等密鑰管理服務

## 疑難排解

### 問題：應用程式找不到環境變數
**解決方案**：
- 確認已設定系統環境變數
- 重啟 IDE 或終端機
- 使用 `echo $env:AZURE_CLIENT_SECRET`（PowerShell）確認變數已設定

### 問題：Azure 部署後無法驗證
**解決方案**：
- 檢查 Azure App Service 的 Configuration 設定
- 確認變數名稱與 properties 檔案一致
- 查看應用程式 Log Stream 確認錯誤訊息

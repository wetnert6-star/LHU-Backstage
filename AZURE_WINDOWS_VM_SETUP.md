# Azure VM Windows 環境設定指南

## 🖥️ Windows VM 設定步驟

### 1. 安裝 Java 17
1. 在 Azure VM 中開啟瀏覽器
2. 訪問 https://adoptium.net/
3. 下載 Eclipse Temurin 17 (LTS)
4. 安裝 JDK

### 2. 驗證 Java 安裝
開啟 PowerShell 或命令提示字元：
```cmd
java -version
javac -version
```

### 3. 設定 JAVA_HOME（如果需要）
```cmd
# 設定環境變數
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot"
```

### 4. 設定防火牆
以管理員身份執行 PowerShell：
```powershell
New-NetFirewallRule -DisplayName "Spring Boot 8087" -Direction Inbound -Protocol TCP -LocalPort 8087 -Action Allow
```

### 5. 建立應用程式目錄
```cmd
mkdir C:\lhu-backend
mkdir C:\lhu-backend\uploads
```

## 📁 檔案傳輸方式

### 方式一：RDP 剪貼簿共享
1. 在本機 RDP 連線設定中啟用剪貼簿
2. 直接複製貼上小檔案

### 方式二：RDP 磁碟機共享
1. RDP 連線時勾選「磁碟機」
2. 在 VM 中存取 \\tsclient\C\your-path

### 方式三：雲端儲存
1. 使用 OneDrive、Google Drive 等
2. 在 VM 中下載檔案

### 方式四：Git 倉庫
1. 將程式碼推送到 Git
2. 在 VM 中 clone 專案

## 🚀 運行應用程式

### 使用 Gradle（如果有完整專案）
```cmd
cd C:\lhu-backend
gradlew.bat bootRun
```

### 使用 JAR 檔案
```cmd
cd C:\lhu-backend
java -jar lhu-backend-0.0.1-SNAPSHOT.jar
```

### 設定為 Windows 服務（進階）
1. 下載 NSSM (Non-Sucking Service Manager)
2. 使用 NSSM 建立服務：
```cmd
nssm install LHUBackend
nssm set LHUBackend Application "C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot\bin\java.exe"
nssm set LHUBackend AppParameters "-jar C:\lhu-backend\lhu-backend-0.0.1-SNAPSHOT.jar"
nssm set LHUBackend AppDirectory "C:\lhu-backend"
nssm start LHUBackend
```

## 🔍 檢查和測試

### 檢查端口是否在監聽
```cmd
netstat -an | findstr 8087
```

### 本機測試
```cmd
curl http://localhost:8087/api/repairs
```

### 防火牆檢查
```powershell
Get-NetFirewallRule -DisplayName "*8087*"
```

## 📊 監控應用程式

### 查看應用程式輸出
如果直接運行 JAR，輸出會顯示在命令提示字元中

### 使用瀏覽器監控
- Health Check: http://localhost:8087/actuator/health
- Swagger UI: http://localhost:8087/swagger-ui.html

## ⚠️ 注意事項

1. **Azure 網路安全群組**：確保已開放 8087 端口
2. **VM 重啟**：設定應用程式自動啟動
3. **資源使用**：監控 CPU 和記憶體使用量
4. **日誌管理**：設定適當的日誌輸出位置

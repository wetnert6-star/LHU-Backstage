# Azure VM D:\lhu 目錄部署指南

## 🎯 部署概覽

本指南說明如何在 Azure VM 的 `D:\lhu` 目錄中部署 LHU Backend API。

### 環境配置
- **Azure VM 公用 IP**: 20.78.19.10
- **應用程式端口**: 8087
- **部署目錄**: D:\lhu
- **資料庫**: SQL Server (20.78.19.10:1433)

## 📋 部署前檢查清單

### ✅ Azure VM 準備
1. **Java Runtime Environment**
   ```cmd
   java -version
   ```
   需要 Java 17 或更高版本

2. **目錄結構**
   ```cmd
   D:\lhu\
   ├── lhu-backend-azure-vm.jar    (主要應用程式)
   ├── uploads\                    (檔案上傳目錄)
   └── logs\                       (日誌目錄)
   ```

3. **防火牆設定**
   
   **選項 A - 使用 netsh 指令 (推薦)**
   ```cmd
   # 以管理員身份執行 Command Prompt
   netsh advfirewall firewall add rule name="Spring Boot 8087" dir=in action=allow protocol=TCP localport=8087
   ```
   
   **選項 B - 使用 PowerShell**
   ```powershell
   # 以管理員身份執行 PowerShell
   New-NetFirewallRule -DisplayName "Spring Boot 8087" -Direction Inbound -Protocol TCP -LocalPort 8087 -Action Allow
   ```
   
   **選項 C - 圖形介面設定**
   1. 開啟「Windows Defender 防火牆」
   2. 點選「進階設定」
   3. 點選「輸入規則」→「新增規則」
   4. 選擇「連接埠」→「TCP」→「特定本機連接埠：8087」
   5. 選擇「允許連線」→「完成」
   
   **選項 D - 執行自動設定腳本**
   ```cmd
   # 使用提供的防火牆設定腳本
   setup-firewall.bat
   ```

### ✅ 檔案準備
- `lhu-backend-azure-vm.jar` (已針對 D:\lhu 路徑配置)

## 🚀 部署步驟

### 步驟 1：建立目錄結構
```cmd
cd D:\
mkdir lhu
cd lhu
mkdir uploads
mkdir logs
```

### 步驟 2：上傳應用程式
將 `lhu-backend-azure-vm.jar` 上傳到 `D:\lhu\` 目錄

### 步驟 3：執行應用程式

#### 3.1 首次執行前的網路測試
```cmd
# 測試資料庫連線
telnet 20.78.19.10 1433
```
如果 telnet 失敗，請檢查 Azure 網路安全群組設定。

#### 3.2 執行應用程式
```cmd
cd D:\lhu
java -jar lhu-backend-azure-vm.jar
```

#### 3.3 如果出現資料庫連線錯誤，使用偵錯模式

⚠️ **重要發現**：根據診斷結果，您的 Azure VM 缺少重要工具：

**安裝 Telnet 客戶端**：
```cmd
# 以管理員身份執行 PowerShell
Enable-WindowsOptionalFeature -Online -FeatureName TelnetClient
```

**使用增強的連線參數**：
```cmd
java -jar lhu-backend-azure-vm.jar ^
  --spring.datasource.hikari.connection-timeout=60000 ^
  --spring.datasource.hikari.maximum-pool-size=5 ^
  --spring.datasource.hikari.minimum-idle=1 ^
  --spring.datasource.hikari.leak-detection-threshold=300000 ^
  --logging.level.com.zaxxer.hikari=DEBUG
```

### 步驟 4：驗證部署

#### 本機測試 (在 Azure VM 內)
```
http://localhost:8087/actuator/health
http://localhost:8087/api/repairs
```

#### 外部測試 (從任何地方)
```
http://20.78.19.10:8087/actuator/health
http://20.78.19.10:8087/api/repairs
http://20.78.19.10:8087/swagger-ui.html
```

## 🔧 配置詳情

### 資料庫配置
```properties
# 已在 JAR 中配置
spring.datasource.url=jdbc:sqlserver://20.78.19.10:1433;databaseName=lhu;encrypt=false;trustServerCertificate=true
spring.datasource.username=sqladmin
spring.datasource.password=4kClF9ro0juFdE
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.SQLServerDialect
```

### 檔案上傳配置
```properties
# 檔案儲存路徑：D:/lhu/uploads/
file.upload-dir=D:/lhu/uploads/
spring.servlet.multipart.max-file-size=20MB
spring.servlet.multipart.max-request-size=20MB
```

### CORS 配置
```properties
# 支援跨域請求
cors.allowed-origins=*
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
```

## 📊 API 端點

### 🔐 認證相關
- `POST /api/auth/login` - 用戶登入
- `POST /api/auth/register` - 用戶註冊
- `GET /api/auth/captcha` - 取得驗證碼
- `POST /api/auth/reset-password` - 密碼重置

### 🛠️ 設備報修
- `GET /api/repairs` - 查詢所有報修單
- `POST /api/repairs` - 建立報修單
- `GET /api/repairs/{id}` - 查詢特定報修單
- `PUT /api/repairs/{id}` - 更新報修單
- `DELETE /api/repairs/{id}` - 刪除報修單

### 📁 檔案上傳
- `POST /api/files/upload` - 上傳檔案

## 🚨 故障排除

### Java 相關問題
```cmd
# 檢查 Java 版本
java -version

# 如果 Java 未安裝，下載並安裝 OpenJDK 17
# https://adoptium.net/temurin/releases/
```

### 端口相關問題
```cmd
# 檢查端口使用情況
netstat -an | findstr 8087

# 檢查應用程式是否運行
tasklist | findstr java
```

### 防火牆問題
```powershell
# 檢查防火牆規則
Get-NetFirewallRule | Where-Object {$_.DisplayName -like "*8087*"}

# 重新建立防火牆規則
Remove-NetFirewallRule -DisplayName "Spring Boot 8087"
New-NetFirewallRule -DisplayName "Spring Boot 8087" -Direction Inbound -Protocol TCP -LocalPort 8087 -Action Allow
```

### 資料庫連線問題

**診斷結果分析**：
- ✅ 確認在 Azure VM 環境中 (DB-server1, Japan East)
- ✅ VM 內部 IP: 10.0.0.14
- ❌ Ping 20.78.19.10 完全失敗 (100% 封包遺失)
- ❌ Telnet 客戶端未安裝

**最可能的問題**：Azure 網路安全群組 (NSG) 設定問題

**立即解決步驟**：

1. **啟用 Telnet 客戶端**
   ```powershell
   # 以管理員身份執行 PowerShell
   Enable-WindowsOptionalFeature -Online -FeatureName TelnetClient
   ```

2. **檢查 Azure Portal 中的網路設定**
   - 您的 VM: DB-server1 (10.0.0.14)
   - 目標 SQL Server: 20.78.19.10
   - 資源群組: LHU-edu
   - 位置: Japan East

3. **NSG 輸出規則檢查**
   ```cmd
   # VM 的網路安全群組必須允許輸出到 1433 端口
   # 檢查是否有規則阻擋到 20.78.19.10:1433 的連線
   ```

4. **SQL Server 防火牆設定**
   - 在 Azure Portal 找到 IP 20.78.19.10 的 SQL Server
   - 防火牆設定中加入：
     - VM 公用 IP (如果有)
     - VM 私人 IP: 10.0.0.14
     - VM 子網路: 10.0.0.0/24

5. **使用強化的連線參數**
   ```cmd
   java -jar lhu-backend-azure-vm.jar ^
     --spring.datasource.hikari.connection-timeout=60000 ^
     --spring.datasource.hikari.maximum-pool-size=3 ^
     --spring.datasource.hikari.minimum-idle=1 ^
     --spring.datasource.url="jdbc:sqlserver://20.78.19.10:1433;databaseName=lhu;encrypt=false;trustServerCertificate=true;connectRetryCount=3;connectRetryInterval=10"
   ```

**常見錯誤**: `Connect timed out` 或 `TCP/IP 連線失敗`

**解決步驟**:

1. **檢查網路連線**
   ```cmd
   # 重新安裝 telnet 後測試
   telnet 20.78.19.10 1433
   
   # 檢查 DNS 解析
   nslookup 20.78.19.10
   
   # 測試 ping (已知會失敗，但可確認網路路由)
   ping 20.78.19.10
   ```

2. **檢查 Azure 網路安全群組 (NSG)**
   - 登入 Azure Portal
   - 尋找您的 SQL Server 資源
   - 檢查網路安全群組是否允許從您的 Azure VM IP 存取 1433 端口
   - 確認規則: **來源**: VM 子網路, **目的地端口**: 1433, **動作**: 允許

3. **檢查 SQL Server 防火牆設定**
   - 在 Azure Portal 中開啟 SQL Server
   - 檢查「防火牆和虛擬網路」設定
   - 確認您的 Azure VM 的 IP 範圍已被允許

4. **使用替代的連線字串測試**
   ```cmd
   # 使用 SQL Server 命令列工具測試 (如果已安裝)
   sqlcmd -S 20.78.19.10,1433 -U sqladmin -P 4kClF9ro0juFdE -d lhu
   ```

5. **檢查應用程式日誌**
   ```cmd
   # 查看詳細錯誤訊息
   type D:\lhu\logs\spring.log
   
   # 啟用偵錯模式執行
   java -jar lhu-backend-azure-vm.jar --debug --spring.datasource.hikari.connection-timeout=60000
   ```

6. **網路設定檢查**
   ```cmd
   # 檢查本機網路設定
   ipconfig /all
   
   # 檢查路由表
   route print
   
   # 檢查是否有代理設定影響連線
   netsh winhttp show proxy
   ```

## 🔄 設為 Windows 服務 (可選)

### 使用 NSSM 設定服務
1. 下載 [NSSM](https://nssm.cc/download)
2. 安裝服務：
```cmd
nssm install LHUBackend
nssm set LHUBackend Application "C:\Program Files\Java\jdk-17\bin\java.exe"
nssm set LHUBackend AppParameters "-jar D:\lhu\lhu-backend-azure-vm.jar"
nssm set LHUBackend AppDirectory "D:\lhu"
nssm set LHUBackend DisplayName "LHU Backend API Service"
nssm set LHUBackend Description "LHU Backend API Service running on port 8087"
nssm start LHUBackend
```

### 服務管理指令
```cmd
# 啟動服務
nssm start LHUBackend

# 停止服務  
nssm stop LHUBackend

# 重啟服務
nssm restart LHUBackend

# 移除服務
nssm remove LHUBackend
```

## 📈 監控與維護

### 應用程式健康檢查
```
GET http://20.78.19.10:8087/actuator/health
```

### 日誌檔案位置
```
D:\lhu\logs\spring.log
D:\lhu\logs\application.log
```

### 備份建議
定期備份以下目錄：
- `D:\lhu\uploads\` (用戶上傳的檔案)
- `D:\lhu\logs\` (應用程式日誌)

## 🌐 外部存取測試

部署完成後，可以從任何網路存取：

```bash
# 健康檢查
curl http://20.78.19.10:8087/actuator/health

# API 文件
# 在瀏覽器中開啟：http://20.78.19.10:8087/swagger-ui.html

# 測試 API
curl -X GET http://20.78.19.10:8087/api/repairs
```

---

## 📞 支援資訊

如遇到問題，請檢查：
1. Azure VM 防火牆設定
2. Java 安裝和版本
3. 資料庫連線狀態  
4. 應用程式日誌

部署成功後，LHU Backend API 將在 `http://20.78.19.10:8087` 提供服務。

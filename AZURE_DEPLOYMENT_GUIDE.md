# Azure 虛擬機部署指南

## 🌐 Azure 虛擬機配置

### 基本資訊
- **公用 IP**: 20.78.19.10
- **後端端口**: 8087
- **前端存取 URL**: `http://20.78.19.10:8087`

## 🔧 Azure 虛擬機設定步驟

### 1. 網路安全群組 (NSG) 配置
在 Azure Portal 中配置以下輸入規則：

```
規則名稱: Allow-HTTP-8087
優先順序: 1000
來源: Any
來源連接埠範圍: *
目的地: Any
目的地連接埠範圍: 8087
通訊協定: TCP
動作: 允許
```

### 2. 虛擬機防火牆設定 (Linux)
如果是 Linux 虛擬機：
```bash
# Ubuntu/Debian
sudo ufw allow 8087/tcp
sudo ufw reload

# CentOS/RHEL
sudo firewall-cmd --permanent --add-port=8087/tcp
sudo firewall-cmd --reload
```

### 3. 虛擬機防火牆設定 (Windows)
如果是 Windows 虛擬機：
```powershell
# 以管理員身份執行
New-NetFirewallRule -DisplayName "Spring Boot 8087" -Direction Inbound -Protocol TCP -LocalPort 8087 -Action Allow
```

## 📁 部署方式

### 方式一：直接在虛擬機上運行
1. 將整個專案傳輸到 Azure 虛擬機
2. 在虛擬機上安裝 Java 17+
3. 執行應用程式：
```bash
./gradlew bootRun
```

### 方式二：使用 JAR 檔案部署
1. 在本機建置 JAR：
```bash
./gradlew build
```

2. 將 JAR 檔案上傳到虛擬機：
```bash
scp build/libs/lhu-backend-0.0.1-SNAPSHOT.jar user@20.78.19.10:/opt/app/
```

3. 在虛擬機上執行：
```bash
java -jar /opt/app/lhu-backend-0.0.1-SNAPSHOT.jar
```

### 方式三：使用 systemd 服務 (推薦)
1. 建立服務檔案：
```bash
sudo nano /etc/systemd/system/lhu-backend.service
```

2. 服務內容：
```ini
[Unit]
Description=LHU Backend Service
After=network.target

[Service]
Type=simple
User=app
WorkingDirectory=/opt/app
ExecStart=/usr/bin/java -jar lhu-backend-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

3. 啟動服務：
```bash
sudo systemctl daemon-reload
sudo systemctl enable lhu-backend
sudo systemctl start lhu-backend
```

## 🌍 前端配置

### JavaScript/React/Vue.js 配置
```javascript
// 生產環境 API 配置
const API_CONFIG = {
  baseURL: "http://20.78.19.10:8087",
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
};

// API 端點
const API_ENDPOINTS = {
  // 驗證相關
  captcha: "http://20.78.19.10:8087/api/auth/captcha",
  login: "http://20.78.19.10:8087/api/auth/login",
  logout: "http://20.78.19.10:8087/api/auth/logout",
  userInfo: "http://20.78.19.10:8087/api/auth/userInfo",
  
  // 報修相關
  repairs: "http://20.78.19.10:8087/api/repairs",
  repairDetail: (id) => `http://20.78.19.10:8087/api/repairs/${id}`,
  updateStatus: (id) => `http://20.78.19.10:8087/api/repairs/${id}/status`
};
```

### 環境變數配置 (推薦)
```javascript
// .env.production
REACT_APP_API_BASE_URL=http://20.78.19.10:8087
VITE_API_BASE_URL=http://20.78.19.10:8087

// 使用方式
const apiBaseUrl = process.env.REACT_APP_API_BASE_URL || process.env.VITE_API_BASE_URL;
```

## 🚀 完整的 API 測試

### 1. 測試基本連線
```bash
# 從任何電腦測試
curl http://20.78.19.10:8087/api/repairs
```

### 2. 測試登入流程
```javascript
// 完整登入範例
async function testAzureAPI() {
  const baseURL = "http://20.78.19.10:8087";
  
  try {
    // 1. 獲取驗證碼
    const captchaResponse = await fetch(`${baseURL}/api/auth/captcha`);
    const captchaData = await captchaResponse.json();
    console.log("驗證碼獲取成功:", captchaData);
    
    // 2. 執行登入
    const loginResponse = await fetch(`${baseURL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        username: 'admin',
        password: 'password123',
        captchaCode: '1234', // 這裡需要真實的驗證碼
        captchaUuid: captchaData.data.captchaUuid
      })
    });
    
    const loginData = await loginResponse.json();
    console.log("登入結果:", loginData);
    
    // 3. 測試報修 API
    if (loginData.success) {
      const repairsResponse = await fetch(`${baseURL}/api/repairs`, {
        headers: {
          'Authorization': `Bearer ${loginData.data.accessToken}`
        }
      });
      const repairsData = await repairsResponse.json();
      console.log("報修資料:", repairsData);
    }
    
  } catch (error) {
    console.error("API 測試失敗:", error);
  }
}
```

## 🔒 安全性考量

### 1. HTTPS 配置 (建議)
```properties
# application.properties 添加 HTTPS
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=your-password
server.ssl.key-store-type=PKCS12
```

### 2. 網域名稱配置 (可選)
如果您有網域名稱，可以設定 A 記錄指向 `20.78.19.10`：
```
yourdomain.com -> 20.78.19.10
```

然後前端可以使用：
```javascript
const API_BASE_URL = "http://yourdomain.com:8087";
```

### 3. 反向代理配置 (進階)
使用 Nginx 作為反向代理：
```nginx
server {
    listen 80;
    server_name 20.78.19.10;
    
    location / {
        proxy_pass http://localhost:8087;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## 📊 監控和日誌

### 檢查應用程式狀態
```bash
# 檢查端口是否監聽
netstat -tlnp | grep 8087

# 檢查應用程式日誌
journalctl -u lhu-backend -f

# 檢查 Java 程序
ps aux | grep java
```

### Health Check
```bash
# 健康檢查端點
curl http://20.78.19.10:8087/actuator/health
```

## 🎯 部署檢查清單

- [ ] Azure NSG 規則配置 (開放 8087 端口)
- [ ] 虛擬機防火牆配置
- [ ] Java 17+ 安裝
- [ ] 應用程式部署並啟動
- [ ] 端口 8087 監聽確認
- [ ] API 連線測試成功
- [ ] 前端配置更新
- [ ] 跨域存取測試
- [ ] SSL 憑證配置 (可選)
- [ ] 監控和日誌設定

完成這些步驟後，您的前端就可以從任何網路存取 `http://20.78.19.10:8087` 的後端 API 了！

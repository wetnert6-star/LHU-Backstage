# 🚀 Azure VM 快速部署指南

## 📋 部署檢查清單

### 階段一：Azure 網路設定
- [ ] **NSG 規則**: 開放 8087 端口 (TCP)
- [ ] **公用 IP**: 確認 20.78.19.10 已分配
- [ ] **VM 規格**: 至少 2GB RAM, 1 vCPU

### 階段二：檔案傳輸
```bash
# 1. 傳輸 JAR 檔案
scp build/libs/lhu-backend-0.0.1-SNAPSHOT.jar user@20.78.19.10:/tmp/

# 2. 傳輸部署腳本
scp azure-deploy.sh user@20.78.19.10:/tmp/
```

### 階段三：VM 設定
```bash
# 1. 登入 Azure VM
ssh user@20.78.19.10

# 2. 執行部署腳本
chmod +x /tmp/azure-deploy.sh
sudo /tmp/azure-deploy.sh

# 3. 移動 JAR 檔案到正確位置
sudo mv /tmp/lhu-backend-0.0.1-SNAPSHOT.jar /opt/lhu-backend/

# 4. 啟動服務
sudo systemctl start lhu-backend

# 5. 檢查服務狀態
sudo systemctl status lhu-backend
```

### 階段四：測試驗證
```bash
# 1. 檢查端口監聽
sudo netstat -tlnp | grep 8087

# 2. 本地測試
curl http://localhost:8087/api/repairs

# 3. 外部測試 (從其他電腦)
curl http://20.78.19.10:8087/api/repairs
```

## 🔧 服務管理指令

```bash
# 啟動服務
sudo systemctl start lhu-backend

# 停止服務
sudo systemctl stop lhu-backend

# 重啟服務
sudo systemctl restart lhu-backend

# 查看狀態
sudo systemctl status lhu-backend

# 查看日誌
sudo journalctl -u lhu-backend -f

# 查看應用程式日誌
tail -f /opt/lhu-backend/logs/application.log
```

## 🌐 前端配置

部署完成後，前端應使用以下配置：

```javascript
// 生產環境 API 配置
const API_BASE_URL = "http://20.78.19.10:8087";

// 完整端點列表
const ENDPOINTS = {
  captcha: `${API_BASE_URL}/api/auth/captcha`,
  login: `${API_BASE_URL}/api/auth/login`,
  logout: `${API_BASE_URL}/api/auth/logout`,
  repairs: `${API_BASE_URL}/api/repairs`,
  health: `${API_BASE_URL}/actuator/health`,
  swagger: `${API_BASE_URL}/swagger-ui.html`
};
```

## 🔍 故障排除

### 問題：無法從外部存取
```bash
# 檢查防火牆
sudo ufw status
sudo ufw allow 8087/tcp

# 檢查端口監聽
sudo ss -tlnp | grep 8087
```

### 問題：服務啟動失敗
```bash
# 查看詳細錯誤
sudo journalctl -u lhu-backend --no-pager -l

# 檢查 Java 版本
java -version

# 手動測試 JAR
cd /opt/lhu-backend
java -jar lhu-backend-0.0.1-SNAPSHOT.jar
```

### 問題：資料庫連線失敗
```bash
# 檢查資料庫連線
telnet 20.78.19.10 1433

# 檢查應用程式日誌中的錯誤
grep -i "database\|connection" /opt/lhu-backend/logs/application.log
```

## 📊 監控端點

- **健康檢查**: http://20.78.19.10:8087/actuator/health
- **API 文檔**: http://20.78.19.10:8087/swagger-ui.html
- **應用資訊**: http://20.78.19.10:8087/actuator/info

## 🔄 更新部署

當需要更新應用程式時：

```bash
# 1. 停止服務
sudo systemctl stop lhu-backend

# 2. 備份當前版本
sudo cp /opt/lhu-backend/lhu-backend-0.0.1-SNAPSHOT.jar /opt/lhu-backend/backup/

# 3. 上傳新版本
scp build/libs/lhu-backend-0.0.1-SNAPSHOT.jar user@20.78.19.10:/tmp/
sudo mv /tmp/lhu-backend-0.0.1-SNAPSHOT.jar /opt/lhu-backend/

# 4. 重啟服務
sudo systemctl start lhu-backend

# 5. 驗證更新
curl http://20.78.19.10:8087/actuator/health
```

## 🎯 成功指標

部署成功後，您應該能夠：
- ✅ 從任何網路存取 http://20.78.19.10:8087/api/repairs
- ✅ 正常執行登入流程
- ✅ 建立和查詢報修單
- ✅ 查看 Swagger API 文檔
- ✅ 檢查健康狀態端點
